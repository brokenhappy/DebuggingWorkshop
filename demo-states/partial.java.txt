package com.woutwerkman.debuggingworkshop;

/** A booking's start and end, expressed as whole hours. */
public final class Booking {
    private final int startHour;
    private final int endHour;

    public Booking(int startHour, int endHour) {
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public boolean overlaps(Booking existing) {
        return startHour < existing.endHour && existing.startHour <= endHour;
    }

    @Override
    public String toString() {
        return String.format("%02d:00 - %02d:00", startHour, endHour);
    }
}
