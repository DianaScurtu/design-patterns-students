package com.campushub.service;

import com.campushub.domain.Event;
import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;
import com.campushub.dto.EventContracts.CreateEvent;
import com.campushub.dto.EventContracts.EventView;
import com.campushub.exception.CampusException;
import com.campushub.patterns.creational.abstractfactory.ResourceFactories;
import com.campushub.patterns.creational.builder.EventBuilder;
import com.campushub.patterns.creational.factorymethod.EventCreators;
import com.campushub.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class EventService {
    private final EventRepository events;
    private final EventCreators creators;
    private final ResourceFactories factories;

    public EventService(EventRepository events, EventCreators creators, ResourceFactories factories) {
        this.events = events;
        this.creators = creators;
        this.factories = factories;
    }

    public List<EventView> list(String search, EventType type, EventFormat format) {
        String term = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        return events.findAllByOrderByIdAsc().stream()
                .filter(event -> type == null || event.getType() == type)
                .filter(event -> format == null || event.getFormat() == format)
                .filter(event -> (event.getTitle() + " " + event.getOrganizer()).toLowerCase(Locale.ROOT).contains(term))
                .map(EventView::of).toList();
    }

    public EventView detail(long id) { return EventView.of(require(id)); }

    public List<EventView> recent() { return events.findTop5ByOrderByIdDesc().stream().map(EventView::of).toList(); }

    public ResourceFamily resources(EventFormat format) { return factories.resourcesFor(format); }

    @Transactional
    public EventView create(CreateEvent request) {
        var creator = creators.require(request.type());
        ResourceFamily family = resources(request.format());
        EventConfig config = new EventBuilder(request.type(), request.format(), request.title(), request.organizer(),
                request.startsAt(), request.capacity()).price(request.basePrice()).location(request.location())
                .description(request.description()).tags(request.tags()).build();
        return EventView.of(events.save(creator.create(config, family)));
    }

    @Transactional
    public EventView duplicate(long sourceId, String title) {
        Event original = require(sourceId);
        String originalTitle = original.getTitle();
        String newTitle = title == null || title.isBlank()
                ? originalTitle.substring(0, Math.min(113, originalTitle.length())) + " (copy)" : title.strip();
        return EventView.of(events.save(original.copyEdition(newTitle)));
    }

    public String demoProduct() { return creators.require(EventType.WORKSHOP).previewTrack(); }

    public EventConfig demoConfiguration() {
        return new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, "Intro to patterns", "Computing Society",
                LocalDateTime.of(2032, 5, 12, 9, 0), 30).tags(List.of("Java")).build();
    }

    public EventView demoCopy() {
        Event original = events.findAllByOrderByIdAsc().getFirst();
        return EventView.of(original.copyEdition("Preview edition"));
    }

    private Event require(long id) {
        return events.findById(id).orElseThrow(() -> CampusException.missing("Event", id));
    }
}
