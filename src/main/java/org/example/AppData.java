package org.example;

/**
 * Holds all the data in the system. This is the one object that gets saved/loaded with XStream.
 */
public class AppData {

    private MyLinkedList<Campsite> campsites = new MyLinkedList<>();
    private MyLinkedList<Guest> guests = new MyLinkedList<>();

    // counters used to give each new guest/booking a unique number
    private int nextGuestId = 1;
    private int nextBookingId = 1;

    public MyLinkedList<Campsite> getCampsites() {
        return campsites;
    }

    public MyLinkedList<Guest> getGuests() {
        return guests;
    }

    /** Returns the next guest ID and then moves the counter on by one. */
    public int takeNextGuestId() {
        return nextGuestId++;
    }

    public int takeNextBookingId() {
        return nextBookingId++;
    }
}
