package com.woutwerkman.debuggingworkshop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingStoreTest {
    // Example to copy: the request starts when the existing booking ends.
    @Test
    void requestStartingAtExistingEndIsAllowed() {
        BookingStore store = new BookingStore();
        assertTrue(store.addBooking(10, 11));

        assertTrue(store.addBooking(11, 12));
        assertEquals(2, store.getBookings().size());
    }

    @Test
    void genuineOverlapIsRejected() {
        BookingStore store = new BookingStore();
        assertTrue(store.addBooking(11, 13));

        assertFalse(store.addBooking(10, 12));
        assertEquals(1, store.getBookings().size());
    }

    @Test
    void requestEndingAtExistingStartIsAllowed() {
        BookingStore store = new BookingStore();
        assertTrue(store.addBooking(11, 12));

        assertTrue(store.addBooking(10, 11));
        assertEquals(2, store.getBookings().size());
    }

    @Test
    void requestInsideExistingBookingIsRejected() {
        BookingStore store = new BookingStore();
        assertTrue(store.addBooking(9, 12));

        assertFalse(store.addBooking(10, 11));
        assertEquals(1, store.getBookings().size());
    }
}
