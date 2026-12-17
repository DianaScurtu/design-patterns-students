package com.campushub.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Construction value, separate from the JPA entity and its identity. */
public record EventConfig(EventType type, EventFormat format, String title, String organizer,
                          LocalDateTime startsAt, int capacity, BigDecimal basePrice, String location,
                          String description, List<String> tags) {
    public EventConfig {
        tags = List.copyOf(tags);
    }
}
