package com.woutwerkman.debuggingworkshop;

import java.util.ArrayList;
import java.util.List;

/** An in-memory store of booking periods. */
public class BookingStore {
    private final List<Booking> bookings = new ArrayList<>();

    public BookingStore() {
    }

    // The file loader has already checked these saved bookings.
    BookingStore(List<Booking> savedBookings) {
        bookings.addAll(savedBookings);
    }

    // Returns true only when the booking was added.
    public boolean addBooking(Booking requested) {
        if (requested == null) return false;
        int requestedStart = requested.getStartHour();
        int requestedEnd = requested.getEndHour();
        if (requestedStart < 0 || requestedEnd > 24 || requestedStart >= requestedEnd) {
            return false;
        }

        boolean overlaps = bookings.stream().anyMatch(existing -> {
            int existingStart = existing.getStartHour();
            int existingEnd = existing.getEndHour();
            return requestedStart < existingEnd && existingStart <= requestedEnd;
        });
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
