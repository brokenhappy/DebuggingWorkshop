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
    public boolean addBooking(int requestedStart, int requestedEnd) {
        if (requestedStart < 0 || requestedEnd > 24 || requestedStart >= requestedEnd) {
            return false;
        }

        for (Booking existing : bookings) {
            int existingStart = existing.getStartHour();
            int existingEnd = existing.getEndHour();
            boolean overlaps = requestedStart < existingEnd && existingStart <= requestedEnd;
            if (overlaps) {
                return false;
            }
        }

        bookings.add(new Booking(requestedStart, requestedEnd));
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
