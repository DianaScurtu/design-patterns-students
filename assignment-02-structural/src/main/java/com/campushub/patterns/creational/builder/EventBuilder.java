package com.campushub.patterns.creational.builder;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class EventBuilder {
    private final EventType type;
    private final EventFormat format;
    private final String title;
    private final String organizer;
    private final LocalDateTime startsAt;
    private final int capacity;
    private BigDecimal basePrice = new BigDecimal("0.00");
    private String location;
    private String description = "";
    private List<String> tags = List.of();

    public EventBuilder(EventType type, EventFormat format, String title, String organizer,
                        LocalDateTime startsAt, int capacity) {
        this.type = type;
        this.format = format;
        this.title = title;
        this.organizer = organizer;
        this.startsAt = startsAt;
        this.capacity = capacity;
    }

    public EventBuilder price(BigDecimal value) {
        if (value != null) basePrice = value;
        return this;
    }

    public EventBuilder location(String value) { location = value; return this; }

    public EventBuilder description(String value) {
        if (value != null) description = value;
        return this;
    }

    public EventBuilder tags(List<String> value) {
        if (value != null) tags = new ArrayList<>(value);
        return this;
    }

    public EventConfig build() {
        // Validate domain callers too: they don't necessarily enter through Bean Validation.
        if (type == null) throw CampusException.invalid("type", "Choose an event type.");
        if (format == null) throw CampusException.invalid("format", "Choose an event format.");
        if (startsAt == null) throw CampusException.invalid("startsAt", "Choose a start date and time.");
        if (capacity < 1 || capacity > 10000) {
            throw CampusException.invalid("capacity", "Capacity must be between 1 and 10,000.");
        }
        if (basePrice.signum() < 0 || basePrice.scale() > 2
                || basePrice.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw CampusException.invalid("basePrice", "Use a price from 0 to 99,999,999.99 with at most two decimals.");
        }
        String actualLocation = location == null || location.isBlank()
                ? (format == EventFormat.ONLINE ? "Virtual campus" : "Main campus") : location.strip();
        if (actualLocation.length() > 150) throw CampusException.invalid("location", "Use at most 150 characters.");
        if (description.length() > 1000) throw CampusException.invalid("description", "Use at most 1,000 characters.");
        if (tags.size() > 8) throw CampusException.invalid("tags", "Use at most eight tags.");
        List<String> cleanTags = tags.stream().map(tag -> required(tag, "tags", 32)).distinct().toList();
        return new EventConfig(type, format, required(title, "title", 120), required(organizer, "organizer", 100),
                startsAt, capacity, basePrice.setScale(2), actualLocation, description.strip(), cleanTags);
    }

    private static String required(String value, String field, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw CampusException.invalid(field, "Provide text with at most " + max + " characters.");
        }
        return value.strip();
    }
}
