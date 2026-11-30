package org.example;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** All the system logic. The GUI calls these methods; no data is kept in the GUI. */
public class CampsiteManager {

    public static final String ANY_TYPE = "Any";

    private AppData data;

    public CampsiteManager() {
        data = new AppData();
    }

    public MyLinkedList<Campsite> getCampsites() {
        return data.getCampsites();
    }

    public MyLinkedList<Guest> getGuests() {
        return data.getGuests();
    }

    // =====================================================================
    //  Adding things
    // =====================================================================

    /** Finds a campsite by name (ignores case), or null. */
    public Campsite findCampsite(String name) {
        for (Campsite c : data.getCampsites()) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

    /** Adds a campsite. Returns false if the name is taken. */
    public boolean addCampsite(Campsite campsite) {
        if (findCampsite(campsite.getName()) != null) {
            return false;
        }
        data.getCampsites().add(campsite);
        return true;
    }

    /** Adds an area. Returns false if no such campsite or the ID is taken. */
    public boolean addArea(String campsiteName, CampingArea area) {
        Campsite campsite = findCampsite(campsiteName);
        if (campsite == null) {
            return false;
        }
        return campsite.addArea(area);
    }

    /** Adds a plot. Returns false if no such area or the ID is taken. */
    public boolean addPlot(String campsiteName, String areaId, Plot plot) {
        Campsite campsite = findCampsite(campsiteName);
        if (campsite == null) {
            return false;
        }
        CampingArea area = campsite.findArea(areaId);
        if (area == null) {
            return false;
        }
        return area.addPlot(plot);
    }

    /** Creates and adds a guest with the next ID. */
    public Guest addGuest(String name, LocalDate dateOfBirth, String address,
                          String phone, String email, String notes) {
        Guest guest = new Guest(data.takeNextGuestId(), name, dateOfBirth, address, phone, email, notes);
        data.getGuests().add(guest);
        return guest;
    }

    /** Finds a guest by ID, or null. */
    public Guest findGuest(int guestId) {
        for (Guest g : data.getGuests()) {
            if (g.getGuestId() == guestId) {
                return g;
            }
        }
        return null;
    }

    // =====================================================================
    //  Bookings
    // =====================================================================

    /** True if the plot meets the guest's needs and is free on those dates. */
    public boolean plotSuits(Plot plot, LocalDate start, LocalDate end, int numGuests,
                             String type, boolean needsPower, double minSize,
                             int minBedrooms, double budget) {
        // type must match unless "Any"
        if (type != null && !type.equals(ANY_TYPE) && !plot.getType().equals(type)) {
            return false;
        }
        if (needsPower && !plot.isPowered()) {
            return false;
        }
        if (plot.getSize() < minSize) {
            return false;
        }
        if (plot.getBedrooms() < minBedrooms) {
            return false;
        }
        // static dwellings need a bed per guest
        if (plot.isStatic() && plot.getBeds() < numGuests) {
            return false;
        }
        // within budget
        long nights = ChronoUnit.DAYS.between(start, end);
        if (plot.getCostFor(nights) > budget) {
            return false;
        }
        // not already booked
        return plot.isAvailable(start, end);
    }

    /** plotSuits using a booking's stored preferences. */
    private boolean plotSuitsBooking(Plot plot, Booking b) {
        return plotSuits(plot, b.getStartDate(), b.getEndDate(), b.getNumGuests(), b.getPreferredType(),
                b.isNeedsPower(), b.getMinSize(), b.getMinBedrooms(), b.getBudget());
    }

    /**
     * Books the first suitable plot in the area.
     * Returns null if none is free; throws IllegalArgumentException on bad input.
     */
    public Booking makeBooking(int guestId, String campsiteName, String areaId,
                               LocalDate start, LocalDate end, int numGuests, String type,
                               boolean needsPower, double minSize, int minBedrooms, double budget) {
        Guest guest = findGuest(guestId);
        if (guest == null) {
            throw new IllegalArgumentException("No guest with ID " + guestId);
        }
        Campsite campsite = findCampsite(campsiteName);
        if (campsite == null) {
            throw new IllegalArgumentException("No campsite called " + campsiteName);
        }
        CampingArea area = campsite.findArea(areaId);
        if (area == null) {
            throw new IllegalArgumentException("No camping area called " + areaId);
        }
        checkDates(start, end);
        if (numGuests < 1) {
            throw new IllegalArgumentException("Number of guests must be at least 1");
        }

        for (Plot plot : area.getPlots()) {
            if (plotSuits(plot, start, end, numGuests, type, needsPower, minSize, minBedrooms, budget)) {
                Booking booking = new Booking(data.takeNextBookingId(), guestId, start, end,
                        numGuests, type, needsPower, minSize, minBedrooms, budget);
                recordBooking(booking, guest, campsite, area, plot);
                return booking;
            }
        }
        return null;
    }

    /** Adds the booking to the plot and the guest. */
    private void recordBooking(Booking booking, Guest guest, Campsite campsite, CampingArea area, Plot plot) {
        booking.assignTo(campsite, area, plot);
        plot.addBooking(booking);
        guest.getBookings().add(booking);
    }

    /** Checks both dates are set and end is after start. */
    private void checkDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Please pick both dates");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("The end date must be after the start date");
        }
    }

    /** Finds a booking by ID, or null. */
    public Booking findBooking(int bookingId) {
        Plot plot = findPlotWithBooking(bookingId);
        if (plot == null) {
            return null;
        }
        for (Booking b : plot.getBookings()) {
            if (b.getBookingId() == bookingId) {
                return b;
            }
        }
        return null;
    }

    /** Finds the plot holding this booking, or null. */
    private Plot findPlotWithBooking(int bookingId) {
        for (Campsite c : data.getCampsites()) {
            for (CampingArea a : c.getCampingAreas()) {
                for (Plot p : a.getPlots()) {
                    for (Booking b : p.getBookings()) {
                        if (b.getBookingId() == bookingId) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    /** Cancels a pending booking. Returns false if not found or already complete. */
    public boolean cancelBooking(int bookingId) {
        Plot plot = findPlotWithBooking(bookingId);
        if (plot == null) {
            return false;
        }
        Booking booking = findBooking(bookingId);
        if (!booking.isPending()) {
            return false; // already complete
        }
        plot.removeBooking(booking);

        Guest guest = findGuest(booking.getGuestId());
        if (guest != null) {
            guest.getBookings().remove(booking);
        }
        return true;
    }

    // =====================================================================
    //  Removing a plot
    // =====================================================================

    /**
     * Removes a plot. Pending bookings move to another suitable plot in the same campsite,
     * or are cancelled if none suits. Returns a summary message.
     */
    public String removePlot(String campsiteName, String areaId, String plotId) {
        Campsite campsite = findCampsite(campsiteName);
        if (campsite == null) {
            return "Campsite not found.";
        }
        CampingArea area = campsite.findArea(areaId);
        if (area == null) {
            return "Camping area not found.";
        }
        Plot plot = area.findPlot(plotId);
        if (plot == null) {
            return "Plot/pitch not found.";
        }

        // remove first so it can't be picked for its own bookings
        area.getPlots().remove(plot);

        String report = "Removed plot/pitch " + plotId + ".\n";
        int moved = 0;
        int cancelled = 0;

        for (Booking booking : plot.getBookings()) {
            if (!booking.isPending()) {
                continue; // past bookings stay as history
            }

            boolean found = false;
            for (CampingArea otherArea : campsite.getCampingAreas()) {
                for (Plot otherPlot : otherArea.getPlots()) {
                    if (!found && plotSuitsBooking(otherPlot, booking)) {
                        booking.assignTo(campsite, otherArea, otherPlot);
                        otherPlot.addBooking(booking);
                        report += "Booking #" + booking.getBookingId() + " moved to "
                                + otherArea.getAreaId() + " / " + otherPlot.getPlotId() + "\n";
                        found = true;
                        moved++;
                    }
                }
            }

            if (!found) {
                // nowhere to move it, so cancel
                Guest guest = findGuest(booking.getGuestId());
                if (guest != null) {
                    guest.getBookings().remove(booking);
                }
                report += "Booking #" + booking.getBookingId()
                        + " could not be moved and was cancelled (guest " + booking.getGuestId() + ")\n";
                cancelled++;
            }
        }

        report += moved + " booking(s) moved, " + cancelled + " booking(s) cancelled.";
        return report;
    }

    // =====================================================================
    //  Viewing bookings
    // =====================================================================

    /** Pending bookings in one campsite, by area then plot. */
    public String getPendingBookingsReport(String campsiteName) {
        Campsite campsite = findCampsite(campsiteName);
        if (campsite == null) {
            return "Campsite not found.";
        }

        int count = 0;
        double total = 0;
        String report = "=== " + campsite.getName() + " ===\n";

        for (CampingArea area : campsite.getCampingAreas()) {
            report += "  Area: " + area.getAreaId() + "\n";
            for (Plot plot : area.getPlots()) {
                report += "    Plot: " + plot.getPlotId() + " (" + plot.getType() + ")\n";
                for (Booking b : plot.getBookings()) {
                    if (b.isPending()) {
                        Guest guest = findGuest(b.getGuestId());
                        String guestName = (guest == null) ? "?" : guest.getName();
                        report += "      #" + b.getBookingId() + "  " + guestName
                                + " (" + b.getNumGuests() + " guests)  "
                                + b.getStartDate() + " to " + b.getEndDate()
                                + "  €" + String.format("%.2f", b.getTotalCost()) + "\n";
                        count++;
                        total += b.getTotalCost();
                    }
                }
            }
        }
        report += "  Total pending bookings: " + count
                + "   Total value: €" + String.format("%.2f", total) + "\n";
        return report;
    }

    /** Pending bookings for every campsite. */
    public String getAllPendingBookingsReport() {
        if (data.getCampsites().isEmpty()) {
            return "There are no campsites in the system.";
        }

        String report = "";
        int count = 0;
        double total = 0;

        for (Campsite c : data.getCampsites()) {
            report += getPendingBookingsReport(c.getName()) + "\n";
            // add to overall totals
            for (CampingArea a : c.getCampingAreas()) {
                for (Plot p : a.getPlots()) {
                    for (Booking b : p.getBookings()) {
                        if (b.isPending()) {
                            count++;
                            total += b.getTotalCost();
                        }
                    }
                }
            }
        }
        report += "=== OVERALL: " + count + " pending booking(s), total value €"
                + String.format("%.2f", total) + " ===";
        return report;
    }

    /** A guest's details plus pending and past bookings. */
    public String getGuestRecord(int guestId) {
        Guest guest = findGuest(guestId);
        if (guest == null) {
            return "No guest with ID " + guestId;
        }

        String record = "Guest ID: " + guest.getGuestId()
                + "\nName: " + guest.getName()
                + "\nDate of birth: " + guest.getDateOfBirth()
                + "\nAddress: " + guest.getAddress()
                + "\nPhone: " + guest.getPhone()
                + "\nEmail: " + guest.getEmail()
                + "\nNotes: " + guest.getNotes() + "\n";

        String pending = "";
        String past = "";
        for (Booking b : guest.getBookings()) {
            String line = "  #" + b.getBookingId() + "  " + b.getCampsiteName() + " / " + b.getAreaId()
                    + " / " + b.getPlotId() + "  " + b.getStartDate() + " to " + b.getEndDate()
                    + "  €" + String.format("%.2f", b.getTotalCost()) + "\n";
            if (b.isPending()) {
                pending += line;
            } else {
                past += line;
            }
        }

        record += "\nPending bookings:\n" + (pending.isEmpty() ? "  none\n" : pending);
        record += "\nPast bookings:\n" + (past.isEmpty() ? "  none\n" : past);
        return record;
    }

    // =====================================================================
    //  Smart find
    // =====================================================================

    /**
     * Finds the best plot across all campsites (enough stars, facilities, suits guests, in budget).
     * Tries the start date, then shifts forward a day at a time up to flexibleDays.
     * Returns the cheapest match on the earliest date that works, or null.
     */
    public SmartFindResult smartFind(int numGuests, double budget, int minStars, LocalDate start,
                                     int nights, String requiredFacilities, String type,
                                     boolean needsPower, int flexibleDays) {
        if (start == null || nights < 1) {
            throw new IllegalArgumentException("Please give a start date and at least 1 night");
        }

        MyLinkedList<String> facilityList = splitFacilities(requiredFacilities);

        for (int shift = 0; shift <= flexibleDays; shift++) {
            LocalDate tryStart = start.plusDays(shift);
            LocalDate tryEnd = tryStart.plusDays(nights);
            SmartFindResult best = null;

            for (Campsite c : data.getCampsites()) {
                if (c.getStars() < minStars) {
                    continue;
                }
                for (CampingArea a : c.getCampingAreas()) {
                    for (Plot p : a.getPlots()) {
                        if (!hasAllFacilities(c, p, facilityList)) {
                            continue;
                        }
                        if (!plotSuits(p, tryStart, tryEnd, numGuests, type, needsPower, 0, 0, budget)) {
                            continue;
                        }
                        double cost = p.getCostFor(nights);
                        // Sorter: keep a running "best" instead of sorting every match.
                        // Sorted by cost (lowest first), then by stars (highest first) on a tie.
                        if (best == null || cost < best.getTotalCost()
                                || (cost == best.getTotalCost() && c.getStars() > best.getCampsite().getStars())) {
                            best = new SmartFindResult(c, a, p, tryStart, tryEnd, cost);
                        }
                    }
                }
            }

            if (best != null) {
                return best; // earliest date wins
            }
        }
        return null;
    }

    /** Splits "pool, wifi" into a list of trimmed facilities. */
    public MyLinkedList<String> splitFacilities(String text) {
        MyLinkedList<String> list = new MyLinkedList<>();
        if (text == null) {
            return list;
        }
        String rest = text;
        while (!rest.isEmpty()) {
            int comma = rest.indexOf(',');
            String part;
            if (comma == -1) {
                part = rest; // last one
                rest = "";
            } else {
                part = rest.substring(0, comma);
                rest = rest.substring(comma + 1);
            }
            if (!part.trim().isEmpty()) {
                list.add(part.trim());
            }
        }
        return list;
    }

    /** True if every facility is at the campsite or on the plot. */
    private boolean hasAllFacilities(Campsite c, Plot p, MyLinkedList<String> facilities) {
        for (String f : facilities) {
            if (!c.hasFacility(f) && !p.hasFacility(f)) {
                return false;
            }
        }
        return true;
    }

    /** Books a smart find result. */
    public Booking bookSmartFindResult(int guestId, SmartFindResult result, int numGuests,
                                       String type, boolean needsPower, double budget) {
        Guest guest = findGuest(guestId);
        if (guest == null) {
            throw new IllegalArgumentException("No guest with ID " + guestId);
        }
        // still free?
        if (!result.getPlot().isAvailable(result.getStartDate(), result.getEndDate())) {
            return null;
        }
        Booking booking = new Booking(data.takeNextBookingId(), guestId, result.getStartDate(),
                result.getEndDate(), numGuests, type, needsPower, 0, 0, budget);
        recordBooking(booking, guest, result.getCampsite(), result.getArea(), result.getPlot());
        return booking;
    }

    // =====================================================================
    //  Reset, save and load
    // =====================================================================

    /** Clears all data. */
    public void reset() {
        data = new AppData();
    }

    /** XStream set up to only load my classes and LocalDate (for security). */
    private XStream createXStream() {
        XStream xstream = new XStream(new DomDriver());
        xstream.addPermission(type -> type != null
                && (type.getName().startsWith("org.example.") || type == LocalDate.class));
        return xstream;
    }

    /** Adds example data for demos. */
    public void addSampleData() {
        Campsite lakeside = new Campsite("Lakeside Park", "1 Shore Road, Killarney", 4,
                "064 123 4567", "Pool, Shop, WiFi, Laundry");
        addCampsite(lakeside);
        addArea("Lakeside Park", new CampingArea("Lake View Area 1", "Right beside the lake"));
        addArea("Lakeside Park", new CampingArea("Woodland Area", "Quiet area in the trees"));
        addPlot("Lakeside Park", "Lake View Area 1", new Plot("LV1", Plot.BUNGALOW, true, 2, 4,
                60, "Air Conditioning, TV", 110, ""));
        addPlot("Lakeside Park", "Lake View Area 1", new Plot("LV2", Plot.EMPTY_PITCH, true, 0, 0,
                80, "Water Tap", 25, ""));
        addPlot("Lakeside Park", "Woodland Area", new Plot("WA1", Plot.MOBILE_HOME, true, 3, 6,
                45, "Heating", 90, ""));
        addPlot("Lakeside Park", "Woodland Area", new Plot("WA2", Plot.EMPTY_PITCH, false, 0, 0,
                100, "", 15, ""));

        Campsite pleasant = new Campsite("Pleasant View", "12 Hill Road, Wexford", 5,
                "053 987 6543", "Gym, Spa, Restaurant, WiFi");
        addCampsite(pleasant);
        addArea("Pleasant View", new CampingArea("Family Area", "Close to the playground"));
        addPlot("Pleasant View", "Family Area", new Plot("PV1", Plot.APARTMENT, true, 2, 5,
                70, "Air Conditioning, WiFi", 130, ""));
        addPlot("Pleasant View", "Family Area", new Plot("PV2", Plot.EMPTY_PITCH, true, 0, 0,
                90, "", 30, ""));

        Guest mary = addGuest("Mary Murphy", LocalDate.of(1990, 5, 14), "5 Main St, Cork",
                "087 111 2222", "mary@example.com", "");
        Guest john = addGuest("John Byrne", LocalDate.of(1985, 11, 2), "8 Park Ave, Dublin",
                "086 333 4444", "john@example.com", "Travelling with a dog");

        LocalDate today = LocalDate.now();
        makeBooking(mary.getGuestId(), "Lakeside Park", "Lake View Area 1",
                today.plusDays(10), today.plusDays(14), 3, Plot.BUNGALOW, true, 0, 1, 1000);
        makeBooking(john.getGuestId(), "Lakeside Park", "Woodland Area",
                today.plusDays(20), today.plusDays(23), 2, ANY_TYPE, false, 0, 0, 500);
        makeBooking(john.getGuestId(), "Pleasant View", "Family Area",
                today.plusDays(5), today.plusDays(7), 2, Plot.EMPTY_PITCH, true, 0, 0, 200);
        // a past booking, to show history
        makeBooking(mary.getGuestId(), "Pleasant View", "Family Area",
                today.minusDays(30), today.minusDays(25), 4, Plot.APARTMENT, true, 0, 2, 1000);
    }

    /** Saves all data to XML. */
    public void save(File file) throws IOException {
        XStream xstream = createXStream();
        try (FileWriter writer = new FileWriter(file)) {
            xstream.toXML(data, writer);
        }
    }

    /** Loads all data from XML, replacing current data. */
    public void load(File file) {
        XStream xstream = createXStream();
        data = (AppData) xstream.fromXML(file);
    }
}
