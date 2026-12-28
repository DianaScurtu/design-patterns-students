package com.campushub.patterns.creational.builder;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EventBuilder {
    private static final BigDecimal MAX_BASE_PRICE = new BigDecimal("99999999.99");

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
        this.title = title;
        this.organizer = organizer;
        this.startsAt = startsAt;
        this.capacity = capacity;
    }

    public EventBuilder price(BigDecimal value) {
        basePrice = value;
        return this;
    }

    public EventBuilder location(String value) {
        location = value;
        return this;
    }

    public EventBuilder description(String value) {
        description = value;
        return this;
    }

    public EventBuilder tags(List<String> value) throws CampusException {
        // Snapshot the incoming collection as part of A1-BU-01.
        if (value == null) {
            tags = List.of();
            return this;
        }
        if (value.stream().anyMatch(tag -> tag == null))
            throw CampusException.invalid("A1-BU-01", "tags list contains null elements");
        tags = value.stream().map(String::trim).distinct().toList();
        return this;
    }

    public EventConfig build() throws CampusException {
        // Optional naming idea (not a requirement): "EventDraftBuilder".
        // Optional naming idea (not a requirement): "normalizeEventDraft".
        // Optional naming idea (not a requirement): "freezeEditionSettings".
        // Earlier design notes used "draftMetadata".
        // Earlier design notes used "edition setup handshake".
        // TODO [A1-BU-01] Build a validated configuration, never a partially valid JPA
        // entity.
        // Keep required fields required and apply the documented currency, location and
        // tag defaults.
        // Criteria: validate non-HTTP callers too, and make earlier configurations
        // immune to later
        // changes to the builder or input collection. Why should validation happen at
        // the boundary?
        if (type != null && format != null && startsAt != null) {
            return new EventConfig(
                    type,
                    format,
                    validateStringField(title, 120, null),
                    validateStringField(organizer, 100, null),
                    startsAt,
                    validateCapacity(capacity),
                    validateBasePrice(basePrice),
                    validateLocation(location),
                    validateStringField(description, 1_000, ""),
                    validateTags(tags));
        }
        throw CampusException.invalid("A1-BU-01", "required fields are missing");
    }

    /**
     * Returns a validated capacity value according to the specified constraints.
     *
     * @param capacity The capacity value to validate.
     * @return The validated capacity value.
     * @throws CampusException If the capacity is invalid.
     */
    private int validateCapacity(int capacity) throws CampusException {
        if (capacity < 1 || capacity > 10_000)
            throw CampusException.invalid("A1-BU-01", "capacity is invalid");
        return capacity;
    }

    /**
     * Returns a validated base price value according to the specified constraints.
     *
     * @param basePrice The base price value to validate.
     * @return The validated base price value.
     * @throws CampusException If the base price is invalid.
     */
    private BigDecimal validateBasePrice(BigDecimal basePrice) throws CampusException {
        if (basePrice == null)
            return BigDecimal.ZERO.setScale(2);
        if (basePrice.signum() < 0 || basePrice.compareTo(MAX_BASE_PRICE) > 0 || basePrice.scale() > 2)
            throw CampusException.invalid("A1-BU-01", "basePrice is invalid");
        return basePrice;
    }

    /**
     * Returns a validated location value according to the specified constraints.
     *
     * @param location The location value to validate.
     * @return The validated location value.
     * @throws CampusException If the location is invalid.
     */
    private String validateLocation(String location) throws CampusException {
        String defaultLocation = switch (format) {
            case ONLINE -> "Virtual campus";
            case PHYSICAL -> "Main campus";
            default -> "Unknown location";
        };
        return validateStringField(location, 150, defaultLocation);
    }

    /**
     * Returns a validated list of tags according to the specified constraints.
     *
     * @param tags The list of tags to validate.
     * @return The validated list of tags.
     * @throws CampusException If the list of tags is invalid.
     */
    private List<String> validateTags(List<String> tags) throws CampusException {
        if (tags == null)
            return List.of();
        if (tags.size() > 8)
            throw CampusException.invalid("A1-BU-01", "tags list exceeds maximum size of 8");
        if (tags.stream().anyMatch(tag -> tag.length() == 0 || tag.length() > 32))
            throw CampusException.invalid("A1-BU-01", "tags list contains elements with invalid length");
        return tags;
    }

    /**
     * Returns a validated string field according to the specified maximum length
     * and default value.
     *
     * @param field        The string field to validate.
     * @param maxLength    The maximum allowed length for the field.
     * @param defaultValue The default value to use if the field is null. If
     *                     defaultValue is null, the field is considered required.
     * @return The validated string field.
     * @throws CampusException If the field is invalid or required but null.
     */
    private String validateStringField(String field, int maxLength, String defaultValue) throws CampusException {
        if (field == null) {
            if (defaultValue != null)
                return defaultValue;
            else
                throw CampusException.invalid("A1-BU-01", "field is required but null");
        }
        String trimmedTitle = field.trim();
        if (trimmedTitle.length() == 0) {
            if (defaultValue != null)
                return defaultValue;
            else
                throw CampusException.invalid("A1-BU-01", "field is empty");
        }
        if (trimmedTitle.length() > maxLength)
            throw CampusException.invalid("A1-BU-01", "field exceeds maximum length of " + maxLength);
        return field.trim();
    }
}
