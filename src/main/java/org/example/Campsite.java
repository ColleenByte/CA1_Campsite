package org.example;

/** A campsite, with its own camping areas. */
public class Campsite {

    private String name;
    private String address;
    private int stars;
    private String contact;
    private String facilities; // comma separated
    private MyLinkedList<CampingArea> campingAreas;

    public Campsite(String name, String address, int stars, String contact, String facilities) {
        this.name = name;
        this.address = address;
        this.stars = stars;
        this.contact = contact;
        this.facilities = facilities;
        this.campingAreas = new MyLinkedList<>();
    }

    /** Finds an area by ID (ignores case). */
    public CampingArea findArea(String areaId) {
        for (CampingArea area : campingAreas) {
            if (area.getAreaId().equalsIgnoreCase(areaId)) {
                return area;
            }
        }
        return null;
    }

    /** Adds an area if its ID is unused. Returns true if added. */
    public boolean addArea(CampingArea area) {
        if (findArea(area.getAreaId()) != null) {
            return false;
        }
        campingAreas.add(area);
        return true;
    }

    /** True if the facilities text contains this facility. */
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

    /** Details for the drill-down view. */
    public String getDetails() {
        return "Campsite: " + name
                + "\nAddress: " + address
                + "\nStars: " + stars
                + "\nContact: " + contact
                + "\nFacilities: " + facilities
                + "\nCamping areas: " + campingAreas.size();
    }

    /** Text for the tree view. */
    @Override
    public String toString() {
        return name + " (" + stars + " stars)";
    }
}
