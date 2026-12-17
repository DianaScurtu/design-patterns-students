package com.campushub.controller;

import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;
import com.campushub.dto.EventContracts.CreateEvent;
import com.campushub.dto.EventContracts.DuplicateEdition;
import com.campushub.dto.EventContracts.EventView;
import com.campushub.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService events;

    public EventController(EventService events) { this.events = events; }

    @GetMapping
    List<EventView> list(@RequestParam(required = false) String q, @RequestParam(required = false) EventType type,
                         @RequestParam(required = false) EventFormat format) {
        return events.list(q, type, format);
    }

    @GetMapping("/{id}")
    EventView detail(@PathVariable long id) { return events.detail(id); }

    @GetMapping("/resources")
    ResourceFamily resources(@RequestParam EventFormat format) { return events.resources(format); }

    @PostMapping
    ResponseEntity<EventView> create(@Valid @RequestBody CreateEvent request) {
        return created(events.create(request));
    }

    @PostMapping("/{id}/duplicate")
    ResponseEntity<EventView> duplicate(@PathVariable long id, @Valid @RequestBody(required = false) DuplicateEdition body) {
        return created(events.duplicate(id, body == null ? null : body.title()));
    }

    private ResponseEntity<EventView> created(EventView view) {
        return ResponseEntity.created(URI.create("/api/events/" + view.id())).body(view);
    }
}
