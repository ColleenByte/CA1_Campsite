package org.example;

/**
 * A campsite. Each campsite has its own list of camping areas.
 */
public class Campsite {

    private String name;
    private String address;
    private int stars;
    private String contact;
    private String facilities; // e.g. "Pool, Gym, WiFi" (comma separated)
    private MyLinkedList<CampingArea> campingAreas;

    public Campsite(String name, String address, int stars, String contact, String facilities) {
        this.name = name;
        this.address = address;
        this.stars = stars;
        this.contact = contact;
        this.facilities = facilities;
        this.campingAreas = new MyLinkedList<>();
    }

    /** Looks for a camping area in this campsite by its identifier (ignores case). */
    public CampingArea findArea(String areaId) {
        for (CampingArea area : campingAreas) {
            if (area.getAreaId().equalsIgnoreCase(areaId)) {
                return area;
            }
        }
        return null; // not found
    }

    /**
     * Adds a camping area, but only if no other area in this campsite has the same identifier.
     * Returns true if it was added.
     */
    public boolean addArea(CampingArea area) {
        if (findArea(area.getAreaId()) != null) {
            return false; // identifier already used in this campsite
        }
        campingAreas.add(area);
        return true;
    }

    /** Checks if the campsite has a facility (e.g. "pool") in its facilities text. */
    public boolean hasFacility(String facility) {
        return facilities != null && facilities.toLowerCase().contains(facility.toLowerCase().trim());
    }

    // ---------- getters and setters ----------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getFacilities() {
        return facilities;
    }

    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }

    public MyLinkedList<CampingArea> getCampingAreas() {
        return campingAreas;
    }

    /** Full details, used in the drill-down view. */
    public String getDetails() {
        return "Campsite: " + name
                + "\nAddress: " + address
                + "\nStars: " + stars
                + "\nContact: " + contact
                + "\nFacilities: " + facilities
                + "\nCamping areas: " + campingAreas.size();
    }

    /** Short text used in the tree view. */
    @Override
    public String toString() {
        return name + " (" + stars + " stars)";
    }
}
