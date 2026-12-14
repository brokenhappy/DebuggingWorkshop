package com.woutwerkman.debuggingworkshop;

/** A booking's start and end, expressed as whole hours. */
public class DatePeriod {
    private final int startHour;
    private final int endHour;

    public DatePeriod(int startHour, int endHour) {
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }
}
