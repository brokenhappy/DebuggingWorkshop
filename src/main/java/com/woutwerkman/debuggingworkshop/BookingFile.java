package com.woutwerkman.debuggingworkshop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes one start,end pair per line. */
class BookingFile {
    static List<Booking> load(Path file) throws IOException {
        List<Booking> bookings = new ArrayList<>();
        if (Files.notExists(file)) {
            return bookings;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String[] hours = lines.get(i).split(",", -1);
            if (hours.length != 2) {
                throw new IOException("Invalid booking on line " + (i + 1));
            }
            try {
                Booking booking = new Booking(Integer.parseInt(hours[0].trim()),
                        Integer.parseInt(hours[1].trim()));
                checkBooking(booking, bookings);
                bookings.add(booking);
            } catch (NumberFormatException exception) {
                throw new IOException("Invalid hours on line " + (i + 1), exception);
            }
        }
        return bookings;
    }

    static void save(Path file, List<Booking> bookings) throws IOException {
        StringBuilder text = new StringBuilder();
        List<Booking> checked = new ArrayList<>();
        for (Booking booking : bookings) {
            checkBooking(booking, checked);
            checked.add(booking);
            text.append(booking.getStartHour()).append(',').append(booking.getEndHour()).append('\n');
        }

        Path destination = file.toAbsolutePath();
        Path temporary = Files.createTempFile(destination.getParent(), ".bookings-", ".tmp");
        try {
            Files.writeString(temporary, text, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void checkBooking(Booking booking, List<Booking> existing) throws IOException {
        int start = booking.getStartHour();
        int end = booking.getEndHour();
        if (start < 0 || end > 24 || start >= end) {
            throw new IOException("Booking hours must be between 0 and 24, with start before end");
        }
        // File validation stays correct in every intentional workshop demo state.
        boolean overlaps = existing.stream().anyMatch(other ->
                start < other.getEndHour() && other.getStartHour() < end);
        if (overlaps) {
            throw new IOException("Saved bookings overlap");
        }
    }
}
