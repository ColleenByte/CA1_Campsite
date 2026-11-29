package org.example;

import java.time.LocalDate;

/**
 * The result of a "smart find" search: where and when the guest could stay, and the price.
 */
public class SmartFindResult {

    private Campsite campsite;
    private CampingArea area;
    private Plot plot;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalCost;

    public SmartFindResult(Campsite campsite, CampingArea area, Plot plot,
                           LocalDate startDate, LocalDate endDate, double totalCost) {
        this.campsite = campsite;
        this.area = area;
        this.plot = plot;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalCost = totalCost;
    }

    public Campsite getCampsite() {
        return campsite;
    }

    public CampingArea getArea() {
        return area;
    }

    public Plot getPlot() {
        return plot;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    @Override
    public String toString() {
        return "Best match found:"
                + "\nCampsite: " + campsite.getName() + " (" + campsite.getStars() + " stars)"
                + "\nCamping area: " + area.getAreaId()
                + "\nPlot/pitch: " + plot.getPlotId() + " - " + plot.getType()
                + "\nDates: " + startDate + " to " + endDate
                + "\nTotal cost: €" + String.format("%.2f", totalCost);
    }
}
