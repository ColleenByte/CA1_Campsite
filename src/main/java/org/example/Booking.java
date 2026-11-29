package org.example;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A booking made by a guest for a plot/pitch.
 * It also stores the guest's preferences, so that if the plot is removed
 * the booking can be moved to another plot that still suits them.
 */
public class Booking {

    private int bookingId;
    private int guestId;
    private String campsiteName;
    private String areaId;
    private String plotId;
    private LocalDate startDate; // check-in day
    private LocalDate endDate;   // check-out day

    // the guest's preferences
    private int numGuests;
    private String preferredType; // a plot type, or "Any"
    private boolean needsPower;
    private double minSize;
    private int minBedrooms;
    private double budget;        // the most they want to pay for the whole stay

    private double totalCost;

    public Booking(int bookingId, int guestId, LocalDate startDate, LocalDate endDate,
                   int numGuests, String preferredType, boolean needsPower,
                   double minSize, int minBedrooms, double budget) {
        this.bookingId = bookingId;
        this.guestId = guestId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.numGuests = numGuests;
        this.preferredType = preferredType;
        this.needsPower = needsPower;
        this.minSize = minSize;
        this.minBedrooms = minBedrooms;
        this.budget = budget;
    }

    /** Number of nights between the start and end date. */
    public long getNights() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /** A booking is pending if it hasn't finished yet (the check-out day is today or later). */
    public boolean isPending() {
        return !endDate.isBefore(LocalDate.now());
    }

    /** Records which plot this booking is for and works out the price. */
    public void assignTo(Campsite campsite, CampingArea area, Plot plot) {
        this.campsiteName = campsite.getName();
        this.areaId = area.getAreaId();
        this.plotId = plot.getPlotId();
        this.totalCost = plot.getCostFor(getNights());
    }

    // ---------- getters ----------

    public int getBookingId() {
        return bookingId;
    }

    public int getGuestId() {
        return guestId;
    }

    public String getCampsiteName() {
        return campsiteName;
    }

    public String getAreaId() {
        return areaId;
    }

    public String getPlotId() {
        return plotId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getNumGuests() {
        return numGuests;
    }

    public String getPreferredType() {
        return preferredType;
    }

    public boolean isNeedsPower() {
        return needsPower;
    }

    public double getMinSize() {
        return minSize;
    }

    public int getMinBedrooms() {
        return minBedrooms;
    }

    public double getBudget() {
        return budget;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public String getDetails() {
        return "Booking #" + bookingId
                + "\nGuest ID: " + guestId
                + "\nCampsite: " + campsiteName
                + "\nCamping area: " + areaId
                + "\nPlot/pitch: " + plotId
                + "\nDates: " + startDate + " to " + endDate + " (" + getNights() + " nights)"
                + "\nNumber of guests: " + numGuests
                + "\nTotal cost: €" + String.format("%.2f", totalCost)
                + "\nStatus: " + (isPending() ? "Pending" : "Complete");
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " - Guest " + guestId + " (" + startDate + " to " + endDate + ")";
    }
}
