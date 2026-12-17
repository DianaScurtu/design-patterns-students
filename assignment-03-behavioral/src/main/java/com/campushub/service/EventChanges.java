package com.campushub.service;

import com.campushub.domain.Event;
import com.campushub.domain.EventStatus;
import com.campushub.dto.EventContracts.EventView;
import com.campushub.dto.NotificationContracts.ChangeResult;
import com.campushub.dto.NotificationContracts.ReviseEvent;
import com.campushub.exception.CampusException;
import com.campushub.patterns.behavioral.observer.EventChange;
import com.campushub.patterns.behavioral.observer.EventChange.Kind;
import com.campushub.patterns.behavioral.observer.EventSubject;
import com.campushub.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
@Transactional
public class EventChanges {
    private final EventRepository events;
    private final EventSubject subject;
    private final Clock clock;

    public EventChanges(EventRepository events, EventSubject subject, Clock clock) {
        this.events = events;
        this.subject = subject;
        this.clock = clock;
    }

    public ChangeResult revise(long id, ReviseEvent request) {
        Event event = lock(id);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EVENT_CLOSED", "eventId",
                    "Cancelled events cannot be edited.");
        }
        var changes = new ArrayList<String>();
        Kind kind = Kind.UPDATED;
        if (request.title() != null) {
            String title = nonBlank(request.title(), "title");
            if (!event.getTitle().equals(title)) {
                event.reviseTitle(title);
                changes.add("title updated");
            }
        }
        if (request.description() != null && !event.getDescription().equals(request.description().strip())) {
            event.reviseDescription(request.description().strip());
            changes.add("description updated");
        }
        if (request.location() != null) {
            String location = nonBlank(request.location(), "location");
            if (!event.getLocation().equals(location)) {
                event.relocate(location);
                kind = Kind.LOCATION_CHANGED;
                changes.add("location is now " + location);
            }
        }
        if (request.startsAt() != null && !event.getStartsAt().equals(request.startsAt())) {
            if (!request.startsAt().isAfter(LocalDateTime.now(clock))) {
                throw CampusException.invalid("startsAt", "Choose a future start time (UTC).");
            }
            event.reschedule(request.startsAt());
            kind = Kind.SCHEDULE_CHANGED;
            changes.add("start is now " + request.startsAt() + " UTC");
        }
        return changes.isEmpty() ? new ChangeResult(EventView.of(event), 0)
                : publish(event, kind, String.join("; ", changes) + ".");
    }

    public ChangeResult cancel(long id) {
        Event event = lock(id);
        if (event.getStatus() == EventStatus.CANCELLED) return new ChangeResult(EventView.of(event), 0);
        event.cancel();
        return publish(event, Kind.CANCELLED, "This edition will not take place.");
    }

    private ChangeResult publish(Event event, Kind kind, String detail) {
        // Event state and local receipt rows share a transaction; callbacks are synchronous in this app.
        int sent = subject.publish(new EventChange(event.getId(), event.getTitle(), kind, detail));
        return new ChangeResult(EventView.of(event), sent);
    }

    private static String nonBlank(String value, String field) {
        if (value.isBlank()) throw CampusException.invalid(field, "Provide non-blank text.");
        return value.strip();
    }

    private Event lock(long id) { return events.lockById(id).orElseThrow(() -> CampusException.missing("Event", id)); }
}
