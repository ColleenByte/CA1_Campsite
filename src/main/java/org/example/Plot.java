package org.example;

import java.time.LocalDate;

/** A plot/pitch in a camping area: a static dwelling or an empty pitch. */
public class Plot {

    // plot types
    public static final String MOBILE_HOME = "Static Mobile Home";
    public static final String BUNGALOW = "Bungalow";
    public static final String APARTMENT = "Apartment";
    public static final String EMPTY_PITCH = "Empty Pitch";

    private String plotId;
    private String type;
    private boolean powered;
    private int bedrooms;
    private int beds;
    private double size;          // m2
    private String facilities;    // comma separated
    private double costPerNight;  // euro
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
            // empty pitches have no bedrooms/beds
            this.powered = powered;
            this.bedrooms = 0;
            this.beds = 0;
        }
    }

    /** Anything that isn't an empty pitch is a static dwelling. */
    public boolean isStatic() {
        return !EMPTY_PITCH.equals(type);
    }

    /** True if the plot is free between the dates (end date = check-out day). */
    public boolean isAvailable(LocalDate start, LocalDate end) {
        for (Booking b : bookings) {
            // overlap = each starts before the other ends
            if (start.isBefore(b.getEndDate()) && b.getStartDate().isBefore(end)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Sorter: adds a booking in start date order (insertion sort, one item at a time).
     * The list is always sorted, so we just find the right spot and insert there.
     */
    public void addBooking(Booking booking) {
        int index = 0;
        // walk the list until we reach a booking that starts later than the new one
        for (Booking b : bookings) {
            if (booking.getStartDate().isBefore(b.getStartDate())) {
                break; // new booking goes before b
            }
            index++; // same or earlier date, keep going (equal dates stay in the order added)
        }
        // insert at that position (or at the end if no later booking was found)
        bookings.add(index, booking);
    }

    public boolean removeBooking(Booking booking) {
        return bookings.remove(booking);
    }

    /** True if the facilities text contains this facility. */
    public boolean hasFacility(String facility) {
        return facilities != null && facilities.toLowerCase().contains(facility.toLowerCase().trim());
    }

    /** Cost for a number of nights. */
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
