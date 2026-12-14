package com.woutwerkman.debuggingworkshop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingFileTest {
    @TempDir
    Path directory;

    @Test
    void missingFileStartsWithNoBookings() throws IOException {
        assertTrue(BookingFile.load(directory.resolve("bookings.csv")).isEmpty());
    }

    @Test
    void savesAndRestoresTouchingBookings() throws IOException {
        Path file = directory.resolve("bookings.csv");
        Files.writeString(file, "11,12\n10,11\n");

        List<Booking> restored = BookingFile.load(file);
        assertEquals(2, restored.size());
        assertEquals(11, restored.get(0).getStartHour());
        assertEquals(12, restored.get(0).getEndHour());
        assertEquals(10, restored.get(1).getStartHour());
        assertEquals(11, restored.get(1).getEndHour());

        BookingFile.save(file, restored);
        assertEquals("11,12\n10,11\n", Files.readString(file));
        BookingFile.save(file, List.of(new Booking(14, 16)));
        List<Booking> updated = BookingFile.load(file);
        assertEquals(1, updated.size());
        assertEquals(14, updated.get(0).getStartHour());
        assertEquals(16, updated.get(0).getEndHour());
    }

    @Test
    void rejectsInvalidFilesWithoutChangingThem() throws IOException {
        Path file = directory.resolve("bookings.csv");
        Files.writeString(file, "9,10\nnot,a number\n");
        assertThrows(IOException.class, () -> BookingFile.load(file));
        assertEquals("9,10\nnot,a number\n", Files.readString(file));

        Files.writeString(file, "9,11\n10,12\n");
        assertThrows(IOException.class, () -> BookingFile.load(file));
        assertEquals("9,11\n10,12\n", Files.readString(file));
        assertThrows(IOException.class, () -> BookingFile.save(file,
                List.of(new Booking(9, 11), new Booking(10, 12))));
        assertEquals("9,11\n10,12\n", Files.readString(file));
    }
}
