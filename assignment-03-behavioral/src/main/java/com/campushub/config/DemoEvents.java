package com.campushub.config;

import com.campushub.domain.Event;
import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;
import com.campushub.repository.EventRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Order(1)
class DemoEvents implements ApplicationRunner {
    private final EventRepository events;

    DemoEvents(EventRepository events) { this.events = events; }

    @Override
    public void run(ApplicationArguments args) {
        if (events.count() != 0) return;
        // These are pre-existing editions, not a fallback for any create/duplicate endpoint.
        events.saveAll(List.of(
                example(EventType.WORKSHOP, EventFormat.ONLINE, "Java Design Patterns Workshop", "Computing Society",
                        12, 30, "40.00", "Virtual campus", "Hands-on lab",
                        "A guided lab on object design and collaboration.", List.of("Java", "Hands-on")),
                example(EventType.CONFERENCE, EventFormat.PHYSICAL, "Software Architecture Conference", "School of Engineering",
                        16, 120, "100.00", "Engineering Hall", "Talks and panels",
                        "A full day of talks, panels and hallway discussions.", List.of("Architecture", "Talks")),
                example(EventType.HACKATHON, EventFormat.PHYSICAL, "Campus Innovation Hackathon", "Innovation Lab",
                        22, 60, "25.00", "Innovation Lab", "Team challenge",
                        "Build a practical tool for campus life with a small team.", List.of("Teams", "Innovation")),
                example(EventType.WORKSHOP, EventFormat.PHYSICAL, "Field Research Skills Lab", "School of Engineering",
                        27, 1, "12.00", "Library Lab", "Hands-on lab",
                        "A one-seat practice event for testing capacity.", List.of("Research"))));
    }

    private Event example(EventType type, EventFormat format, String title, String organizer, int day, int capacity,
                          String price, String location, String track, String description, List<String> tags) {
        var config = new EventConfig(type, format, title, organizer, LocalDateTime.of(2032, 5, day, 9, 0),
                capacity, new BigDecimal(price), location, description, tags);
        boolean online = format == EventFormat.ONLINE;
        var resources = new ResourceFamily(
                new ResourceFamily.Venue(format, online ? "Virtual meeting room" : "Campus room"),
                new ResourceFamily.Attendance(format, online ? "Online check-in" : "On-site check-in desk"),
                new ResourceFamily.Materials(format, online ? "Digital materials" : "Printed welcome pack"));
        return new Event(config, track, resources);
    }
}
