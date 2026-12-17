package com.campushub.controller;

import com.campushub.service.EventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/explorer")
class CreationalExplorerController {
    private final EventService events;

    CreationalExplorerController(EventService events) { this.events = events; }

    @GetMapping("/A1-FM")
    Map<String, Object> product() { return Map.of("type", "WORKSHOP", "track", events.demoProduct()); }

    @GetMapping("/A1-AF")
    Map<String, Object> resources() {
        return Map.of("online", events.resources(com.campushub.domain.EventFormat.ONLINE),
                "physical", events.resources(com.campushub.domain.EventFormat.PHYSICAL));
    }

    @GetMapping("/A1-BU")
    Object configuration() { return events.demoConfiguration(); }

    @GetMapping("/A1-PR")
    Object copy() { return events.demoCopy(); }
}
