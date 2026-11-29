package org.example;

import java.time.LocalDate;

/**
 * A plot/pitch inside a camping area.
 * It can be a static dwelling (mobile home, bungalow, apartment) or an empty pitch.
 * Each plot keeps its own list of bookings, sorted by start date.
 */
public class Plot {

    // the plot types used in the drop down boxes
    public static final String MOBILE_HOME = "Static Mobile Home";
    public static final String BUNGALOW = "Bungalow";
    public static final String APARTMENT = "Apartment";
    public static final String EMPTY_PITCH = "Empty Pitch";

    private String plotId;
    private String type;
    private boolean powered;
    private int bedrooms;
    private int beds;
    private double size;          // in square metres
    private String facilities;    // e.g. "Air Conditioning, WiFi"
    private double costPerNight;  // in euro
    private String photoUrl;
    private MyLinkedList<Booking> bookings;

    public Plot(String plotId, String type, boolean powered, int bedrooms, int beds,
                double size, String facilities, double costPerNight, String photoUrl) {
        this.plotId = plotId;
        this.type = type;
        this.size = size;
        this.facilities = facilities;
        this.costPerNight = costPerNight;
        this.photoUrl = photoUrl;
        this.bookings = new MyLinkedList<>();

        if (isStatic()) {
            // static dwellings always have power
            this.powered = true;
            this.bedrooms = bedrooms;
            this.beds = beds;
        } else {
            // empty pitches have no bedrooms or beds
            this.powered = powered;
            this.bedrooms = 0;
            this.beds = 0;
        }
    }

    /** Anything that isn't an empty pitch is a static dwelling. */
    public boolean isStatic() {
        return !EMPTY_PITCH.equals(type);
    }

    /**
     * Checks if the plot is free between two dates.
     * The end date is the check-out day, so a new booking can start on the day another one ends.
     */
    public boolean isAvailable(LocalDate start, LocalDate end) {
        for (Booking b : bookings) {
            // two bookings overlap if each one starts before the other one ends
            if (start.isBefore(b.getEndDate()) && b.getStartDate().isBefore(end)) {
                return false;
            }
        }
        return true;
    }

    /** Adds a booking, keeping the list in order of start date. */
    public void addBooking(Booking booking) {
        int index = 0;
        for (Booking b : bookings) {
            if (booking.getStartDate().isBefore(b.getStartDate())) {
                break; // found the spot to insert it
            }
            index++;
        }
        bookings.add(index, booking);
    }

    public boolean removeBooking(Booking booking) {
        return bookings.remove(booking);
    }

    /** Checks if the plot has a facility in its facilities text. */
    public boolean hasFacility(String facility) {
        return facilities != null && facilities.toLowerCase().contains(facility.toLowerCase().trim());
    }

    /** Works out the cost of staying for a number of nights. */
    public double getCostFor(long nights) {
        return nights * costPerNight;
    }

    // ---------- getters and setters ----------

    public String getPlotId() {
        return plotId;
    }

    public String getType() {
        return type;
    }

    public boolean isPowered() {
        return powered;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public int getBeds() {
        return beds;
    }

    public double getSize() {
        return size;
    }

    public String getFacilities() {
        return facilities;
    }

    public double getCostPerNight() {
        return costPerNight;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public MyLinkedList<Booking> getBookings() {
        return bookings;
    }

    public String getDetails() {
        return "Plot/pitch: " + plotId
                + "\nType: " + type
                + "\nPowered: " + (powered ? "Yes" : "No")
                + "\nBedrooms: " + bedrooms
                + "\nBeds: " + beds
                + "\nSize: " + size + " m2"
                + "\nFacilities: " + facilities
                + "\nCost per night: €" + String.format("%.2f", costPerNight)
                + "\nPhoto: " + photoUrl
                + "\nBookings: " + bookings.size();
    }

    @Override
    public String toString() {
        return plotId + " - " + type + " (€" + String.format("%.2f", costPerNight) + "/night)";
    }
}
