package com.campushub.patterns.behavioral.observer;

public record EventChange(long eventId, String eventTitle, Kind kind, String detail) {
    public enum Kind { UPDATED, LOCATION_CHANGED, SCHEDULE_CHANGED, CANCELLED }

    public String subject() {
        return switch (kind) {
            case UPDATED -> "Event updated";
            case LOCATION_CHANGED -> "Event location changed";
            case SCHEDULE_CHANGED -> "Event schedule changed";
            case CANCELLED -> "Event cancelled";
        };
    }
}
