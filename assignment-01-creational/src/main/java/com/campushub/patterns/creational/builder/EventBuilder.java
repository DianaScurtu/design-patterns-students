package com.campushub.patterns.creational.builder;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EventBuilder {
    private final EventType type;
    private final EventFormat format;
    private final String title;
    private final String organizer;
    private final LocalDateTime startsAt;
    private final int capacity;
    private BigDecimal basePrice;
    private String location;
    private String description;
    private List<String> tags;

    public EventBuilder(EventType type, EventFormat format, String title, String organizer,
                        LocalDateTime startsAt, int capacity) {
        this.type = type;
        this.format = format;
        this.title = title.trim();
        this.organizer = organizer.trim();
        this.startsAt = startsAt;
        this.capacity = capacity;
    }

    public EventBuilder price(BigDecimal value) { basePrice = value; return this; }
    public EventBuilder location(String value) { location = value; return this; }
    public EventBuilder description(String value) { description = value; return this; }
    public EventBuilder tags(List<String> value) {
        // Snapshot the incoming collection as part of A1-BU-01.
        tags = value != null ? List.copyOf(value) : List.of();
        return this;
    }

    public EventConfig build() {
        // Optional naming idea (not a requirement): "EventDraftBuilder".
        // Optional naming idea (not a requirement): "normalizeEventDraft".
        // Optional naming idea (not a requirement): "freezeEditionSettings".
        // Earlier design notes used "draftMetadata".
        // Earlier design notes used "edition setup handshake".
        // TODO [A1-BU-01] Build a validated configuration, never a partially valid JPA entity.
        // Keep required fields required and apply the documented currency, location and tag defaults.
        // Criteria: validate non-HTTP callers too, and make earlier configurations immune to later
        // changes to the builder or input collection. Why should validation happen at the boundary?
        validateEventConfig();

        return new EventConfig(
                type,
                format,
                title,
                organizer,
                startsAt,
                capacity,
                basePrice ,
                location != null ? location.trim() : defaultLocation(),
                description,
               formatTags(tags)
        );


        //throw CampusException.incomplete("A1-BU-01");
    }

    private void validateEventConfig() {
        if (type == null || format == null || title == null || organizer == null  || startsAt == null) {
            throw CampusException.invalid("type | format | title | organizer | start","EventConfig is missing required fields: type, format, title, organizer, or startsAt");
        }

        if (title.isBlank() || title.length() > 120) {
            throw CampusException.invalid("title", "EventConfig title must be non-blank and up to 120 characters");
        }

        if (organizer.isBlank() || organizer.length() > 100) {
            throw CampusException.invalid("organizer", "EventConfig title must be non-blank and up to 100 characters");
        }

        if (capacity <= 0 || capacity > 10000) {
            throw CampusException.invalid("capacity", "EventConfig capacity must be between 1 and 10000");
        }

        if (basePrice != null &&
            (basePrice.scale() > 2 ||
             basePrice.compareTo(BigDecimal.ZERO) < 0 ||
             basePrice.compareTo(BigDecimal.valueOf(99999999.99D)) > 0)
        ) {
            throw CampusException.invalid("basePrice", "EventConfig basePrice must be a non-negative decimal with up to 2 decimal places and a maximum value of 99999999.99");
        } else {
            basePrice = BigDecimal.valueOf(0.00D);
        }

        if (description != null && description.length() > 1000) {
            throw CampusException.invalid("description", "EventConfig description must be up to 1000 characters");
        } else {
            description = "";
        }


    }

    private String defaultLocation() {
        return switch (format) {
            case EventFormat.ONLINE -> "Virtual campus";
            case EventFormat.PHYSICAL -> "Main campus";
            default -> "";
        };
    }

    private List<String> formatTags(List<String> tags) {
        return tags.stream()
                .map(String::trim)
                .distinct()
                .toList();
    }
}
