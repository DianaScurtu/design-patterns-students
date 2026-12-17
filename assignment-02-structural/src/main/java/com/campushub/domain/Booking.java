package com.campushub.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "participant_id"}))
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;
    @ElementCollection @CollectionTable(name = "booking_addons")
    @Enumerated(EnumType.STRING) @Column(name = "addon")
    private Set<AddOn> addons = new HashSet<>();
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Channel channel;
    @Column(nullable = false)
    private Instant bookedAt;
    @Column(nullable = false)
    private String confirmationReference;

    protected Booking() {}

    public Booking(Event event, Participant participant, Set<AddOn> addons, BigDecimal total,
                   Channel channel, Instant bookedAt, String confirmationReference) {
        this.event = event;
        this.participant = participant;
        this.addons.addAll(addons);
        this.total = total;
        this.channel = channel;
        this.bookedAt = bookedAt;
        this.confirmationReference = confirmationReference;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public Participant getParticipant() { return participant; }
    public Set<AddOn> getAddons() { return Set.copyOf(addons); }
    public BigDecimal getTotal() { return total; }
    public Channel getChannel() { return channel; }
    public Instant getBookedAt() { return bookedAt; }
    public String getConfirmationReference() { return confirmationReference; }
}
