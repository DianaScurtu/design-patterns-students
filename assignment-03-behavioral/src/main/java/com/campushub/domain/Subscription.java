package com.campushub.domain;

import jakarta.persistence.Column;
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

@Entity
@Table(name = "subscriptions", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "participant_id", "channel"}))
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Channel channel;

    protected Subscription() {}

    public Subscription(Event event, Participant participant, Channel channel) {
        this.event = event;
        this.participant = participant;
        this.channel = channel;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public Participant getParticipant() { return participant; }
    public Channel getChannel() { return channel; }
}
