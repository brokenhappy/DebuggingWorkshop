package com.woutwerkman.debuggingworkshop;

import java.util.ArrayList;
import java.util.List;

/** An in-memory store of booking periods. */
public class BookingStore {
    private final List<Booking> bookings = new ArrayList<>();

    public BookingStore() {
    }

    BookingStore(List<Booking> savedBookings) {
        bookings.addAll(savedBookings);
    }

    // Returns true only when the booking was added.
    public boolean addBooking(Booking requested) {
        if (requested == null) return false;
        if (requested.getStartHour() < 0 || requested.getEndHour() > 24 || requested.getStartHour() >= requested.getEndHour()) {
            return false;
        }

        boolean overlaps = bookings
            .stream()
            .anyMatch(requested::overlaps);
        if (overlaps) {
            return false;
        }

        bookings.add(requested);
        return true;
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(bookings);
    }

    public boolean removeBooking(Booking booking) {
        return bookings.remove(booking);
    }

    public void clearBookings() {
        bookings.clear();
    }
}
