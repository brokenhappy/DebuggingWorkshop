package com.woutwerkman.debuggingworkshop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingTest {
    @Test
    void identicalAndContainedBookingsOverlap() {
        Booking existing = new Booking(9, 12);
        Booking contained = new Booking(10, 11);

        assertTrue(existing.overlaps(new Booking(9, 12)));
        assertTrue(existing.overlaps(contained));
        assertTrue(contained.overlaps(existing));
    }
}
