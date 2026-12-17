package com.campushub.service;

import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.dto.NotificationContracts.NotificationView;
import com.campushub.dto.NotificationContracts.Subscribe;
import com.campushub.dto.NotificationContracts.SubscriptionView;
import com.campushub.exception.CampusException;
import com.campushub.patterns.behavioral.observer.EventSubject;
import com.campushub.repository.EventRepository;
import com.campushub.repository.NotificationRepository;
import com.campushub.repository.ParticipantRepository;
import com.campushub.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class EventSubscriptions {
    private final EventRepository events;
    private final ParticipantRepository participants;
    private final SubscriptionRepository subscriptions;
    private final NotificationRepository deliveries;
    private final EventSubject subject;

    public EventSubscriptions(EventRepository events, ParticipantRepository participants,
                              SubscriptionRepository subscriptions, NotificationRepository deliveries,
                              EventSubject subject) {
        this.events = events;
        this.participants = participants;
        this.subscriptions = subscriptions;
        this.deliveries = deliveries;
        this.subject = subject;
    }

    public List<SubscriptionView> list(long eventId) {
        if (!events.existsById(eventId)) throw CampusException.missing("Event", eventId);
        return subscriptions.findByEventIdOrderByIdAsc(eventId).stream().map(SubscriptionView::of).toList();
    }

    @Transactional
    public SubscriptionView subscribe(long eventId, Subscribe request) {
        var event = lock(eventId);
        var person = participants.findById(request.participantId())
                .orElseThrow(() -> CampusException.missing("Participant", request.participantId()));
        return SubscriptionView.of(subject.subscribe(event, person, request.channel()));
    }

    @Transactional
    public void unsubscribe(long eventId, long participantId, Channel channel) {
        var event = lock(eventId);
        var person = participants.findById(participantId)
                .orElseThrow(() -> CampusException.missing("Participant", participantId));
        subject.unsubscribe(event, person, channel);
    }

    public List<NotificationView> center(Long eventId) {
        if (eventId != null && !events.existsById(eventId)) throw CampusException.missing("Event", eventId);
        return (eventId == null ? deliveries.findAllByOrderByIdDesc() :
                deliveries.findByEventIdOrderByIdDesc(eventId)).stream().map(NotificationView::of).toList();
    }

    public Map<String, Object> demo() {
        Event event = events.findAllByOrderByIdAsc().get(1);
        return Map.of("event", event.getTitle(), "registeredObservers", subject.observerCount(event.getId()));
    }

    private Event lock(long id) { return events.lockById(id).orElseThrow(() -> CampusException.missing("Event", id)); }
}
