package com.campushub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Snapshot of one local delivery; later event edits cannot change the receipt or the message. */
@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long eventId;
    @Column(nullable = false)
    private String recipient;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Channel channel;
    @Column(nullable = false)
    private String subject;
    @Column(nullable = false, length = 1000)
    private String message;
    @Column(nullable = false)
    private String reference;
    @Column(nullable = false)
    private Instant sentAt;

    protected Notification() {}

    public Notification(long eventId, String recipient, Channel channel, String subject, String message,
                        String reference, Instant sentAt) {
        this.eventId = eventId;
        this.recipient = recipient;
        this.channel = channel;
        this.subject = subject;
        this.message = message;
        this.reference = reference;
        this.sentAt = sentAt;
    }

    public Long getId() { return id; }
    public long getEventId() { return eventId; }
    public String getRecipient() { return recipient; }
    public Channel getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public String getReference() { return reference; }
    public Instant getSentAt() { return sentAt; }
}
