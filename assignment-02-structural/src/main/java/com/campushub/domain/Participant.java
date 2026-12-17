package com.campushub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "participants")
public class Participant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String phone;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private ParticipantCategory category;
    private boolean eligible;

    protected Participant() {}

    public Participant(String name, String email, String phone, ParticipantCategory category, boolean eligible) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.category = category;
        this.eligible = eligible;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public ParticipantCategory getCategory() { return category; }
    public boolean isEligible() { return eligible; }
}
