package com.campushub.domain;

/** Keep the format on each product until the family boundary has checked compatibility. */
public record ResourceFamily(Venue venue, Attendance attendance, Materials materials) {
    public ResourceFamily {
        if (attendance.format() != venue.format() || materials.format() != venue.format()) {
            throw new IllegalArgumentException("Resource products must belong to the same event format");
        }
    }

    public EventFormat format() { return venue.format(); }

    public record Venue(EventFormat format, String label) {}
    public record Attendance(EventFormat format, String label) {}
    public record Materials(EventFormat format, String label) {}
}
