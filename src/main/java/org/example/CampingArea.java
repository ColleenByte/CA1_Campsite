package org.example;

/**
 * A camping area inside a campsite. Each area has its own list of plots/pitches.
 */
public class CampingArea {

    private String areaId;       // e.g. "Lake View Area 1" (must be unique inside its campsite)
    private String description;
    private MyLinkedList<Plot> plots;

    public CampingArea(String areaId, String description) {
        this.areaId = areaId;
        this.description = description;
        this.plots = new MyLinkedList<>();
    }

    /** Looks for a plot in this area by its identifier (ignores case). */
    public Plot findPlot(String plotId) {
        for (Plot plot : plots) {
            if (plot.getPlotId().equalsIgnoreCase(plotId)) {
                return plot;
            }
        }
        return null;
    }

    /** Adds a plot if the identifier isn't already used in this area. Returns true if added. */
    public boolean addPlot(Plot plot) {
        if (findPlot(plot.getPlotId()) != null) {
            return false;
        }
        plots.add(plot);
        return true;
    }

    public String getAreaId() {
        return areaId;
    }

    public void setAreaId(String areaId) {
        this.areaId = areaId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MyLinkedList<Plot> getPlots() {
        return plots;
    }

    public String getDetails() {
        return "Camping area: " + areaId
                + "\nDescription: " + description
                + "\nPlots/pitches: " + plots.size();
    }

    @Override
    public String toString() {
        return areaId;
    }
}
