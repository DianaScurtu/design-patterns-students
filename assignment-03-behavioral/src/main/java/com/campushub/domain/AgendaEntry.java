package com.campushub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "agenda_entries")
public class AgendaEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long eventId;
    private Long parentId;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, length = 400)
    private String description;
    private Integer minutes;

    protected AgendaEntry() {}

    public AgendaEntry(long eventId, Long parentId, String title, String description, Integer minutes) {
        this.eventId = eventId;
        this.parentId = parentId;
        this.title = title;
        this.description = description;
        this.minutes = minutes;
    }

    public Long getId() { return id; }
    public Long getParentId() { return parentId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Integer getMinutes() { return minutes; }
}
