package org.example;

/** All the system data. This is what gets saved/loaded. */
public class AppData {

    private MyLinkedList<Campsite> campsites = new MyLinkedList<>();
    private MyLinkedList<Guest> guests = new MyLinkedList<>();

    // counters for unique IDs
    private int nextGuestId = 1;
    private int nextBookingId = 1;

    public MyLinkedList<Campsite> getCampsites() {
        return campsites;
    }

    public MyLinkedList<Guest> getGuests() {
        return guests;
    }

    /** Returns the next ID and increments the counter. */
    public int takeNextGuestId() {
        return nextGuestId++;
    }

    public int takeNextBookingId() {
        return nextBookingId++;
    }
}
