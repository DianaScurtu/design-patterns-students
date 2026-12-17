package com.campushub.controller;

import com.campushub.dto.EventContracts.EventView;
import com.campushub.repository.EventRepository;
import com.campushub.service.DashboardContributor;
import com.campushub.service.DashboardContributor.Metric;
import com.campushub.service.EventService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;

@RestController
public class DashboardController {
    private final EventRepository events;
    private final EventService eventService;
    private final List<DashboardContributor> contributors;
    private final int phase;

    public DashboardController(EventRepository events, EventService eventService, List<DashboardContributor> contributors,
                               @Value("${campushub.phase}") int phase) {
        this.events = events;
        this.eventService = eventService;
        this.contributors = contributors;
        this.phase = phase;
    }

    @GetMapping("/api/dashboard")
    Dashboard overview() {
        List<Metric> metrics = new ArrayList<>();
        metrics.add(new Metric("Events", events.count()));
        metrics.add(new Metric("Organizers", events.countOrganizers()));
        contributors.forEach(contributor -> metrics.addAll(contributor.metrics()));
        return new Dashboard(phase, metrics, eventService.recent());
    }

    public record Dashboard(int phase, List<Metric> metrics, List<EventView> recentEvents) {}
}
