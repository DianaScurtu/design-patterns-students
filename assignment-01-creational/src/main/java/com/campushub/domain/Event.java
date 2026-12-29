package com.campushub.domain;

import com.campushub.patterns.creational.prototype.EventPrototype;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campus_events")
public class Event implements EventPrototype {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, length = 100)
    private String organizer;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventFormat format;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status = EventStatus.SCHEDULED;
    @Column(nullable = false)
    private LocalDateTime startsAt;
    private int capacity;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    @Column(nullable = false, length = 150)
    private String location;
    @Column(nullable = false, length = 1000)
    private String description;
    @Column(nullable = false)
    private String track;
    @Column(nullable = false)
    private String venueResource;
    @Column(nullable = false)
    private String attendanceResource;
    @Column(nullable = false)
    private String materialsResource;
    @ElementCollection
    @CollectionTable(name = "event_tags")
    @OrderColumn(name = "tag_position")
    @Column(name = "tag", length = 32)
    private List<String> tags = new ArrayList<>();

    protected Event() {
    }

    public Event(EventConfig config, String track, ResourceFamily resources) {
        if (config.format() != resources.format()) {
            throw new IllegalArgumentException("Event and resource formats must match");
        }
        title = config.title();
        organizer = config.organizer();
        type = config.type();
        format = config.format();
        startsAt = config.startsAt();
        capacity = config.capacity();
        basePrice = config.basePrice();
        location = config.location();
        description = config.description();
        this.track = track;
        venueResource = resources.venue().label();
        attendanceResource = resources.attendance().label();
        materialsResource = resources.materials().label();
        tags.addAll(config.tags());
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganizer() {
        return organizer;
    }

    public EventType getType() {
        return type;
    }

    public EventFormat getFormat() {
        return format;
    }

    public EventStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public int getCapacity() {
        return capacity;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getTrack() {
        return track;
    }

    public List<String> getTags() {
        return List.copyOf(tags);
    }

    public void addTag(String tag) {
        tags.add(tag);
    }

    public ResourceFamily resources() {
        return new ResourceFamily(new ResourceFamily.Venue(format, venueResource),
                new ResourceFamily.Attendance(format, attendanceResource),
                new ResourceFamily.Materials(format, materialsResource));
    }

    @Override
    public Event copyEdition(String newTitle) {
        // Optional naming idea (not a requirement): "EditionCopyTemplate".
        // Earlier design notes used "copyAsUpcomingEdition".
        // Earlier design notes used "preservedEditionTags".
        // Earlier design notes used "clonedEditionTagsStayIndependent".
        // Earlier design notes used "an independent edition snapshot".
        // TODO [A1-PR-01] Duplicate this edition as a new scheduled event with
        // independent mutable data.
        // Keep all configuration except the requested title; identity belongs to the
        // new database row.
        // Criteria: editing the copy's tags leaves the original unchanged. Contrast
        // with a shallow clone.
        EventConfig config = new EventConfig(type, format, newTitle, organizer, startsAt, capacity, basePrice,
                location, description, List.copyOf(tags));
        return new Event(config, track, resources());
    }
}
