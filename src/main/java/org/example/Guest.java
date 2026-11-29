package org.example;

import java.time.LocalDate;

/**
 * A guest. A guest can have many bookings across different campsites.
 */
public class Guest {

    private int guestId;
    private String name;
    private LocalDate dateOfBirth;
    private String address;
    private String phone;
    private String email;
    private String notes; // any other information (e.g. "travelling with a dog")
    private MyLinkedList<Booking> bookings;

    public Guest(int guestId, String name, LocalDate dateOfBirth, String address,
                 String phone, String email, String notes) {
        this.guestId = guestId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.bookings = new MyLinkedList<>();
    }

    public int getGuestId() {
        return guestId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public MyLinkedList<Booking> getBookings() {
        return bookings;
    }

    @Override
    public String toString() {
        return guestId + ": " + name;
    }
}
