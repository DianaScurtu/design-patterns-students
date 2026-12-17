package com.campushub.patterns.behavioral.observer;

import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.domain.Subscription;
import com.campushub.exception.CampusException;
import com.campushub.repository.SubscriptionRepository;
import com.campushub.service.NotificationService;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionSubject implements EventSubject {
    private final SubscriptionRepository subscriptions;
    private final NotificationService delivery;

    public SubscriptionSubject(SubscriptionRepository subscriptions, NotificationService delivery) {
        this.subscriptions = subscriptions;
        this.delivery = delivery;
    }

    @Override
    public Subscription subscribe(Event event, Participant participant, Channel channel) {
        // Optional naming idea (not a requirement): "EditionUpdatePublisher".
        // Optional naming idea (not a requirement): "SubscriberDeliveryCallback".
        // Optional naming idea (not a requirement): "EventNoticeRegistration".
        // Optional naming idea (not a requirement): "broadcastEditionUpdate".
        // Earlier design notes used "removeEditionListener".
        // Optional naming idea (not a requirement): "editionObserverRoster".
        // Earlier design notes used "dropsCallbackAfterUnsubscribe".
        // Earlier design notes used "subscription delivery snapshot".
        // TODO [A3-OB-01] Register an observer for this event, participant, and channel once.
        // Registrations must survive the current HTTP request. Repeating the registration is harmless.
        throw CampusException.incomplete("A3-OB-01");
    }

    @Override
    public void unsubscribe(Event event, Participant participant, Channel channel) {
        // TODO [A3-OB-01] Remove that registration. Other channels and events remain subscribed.
        throw CampusException.incomplete("A3-OB-01");
    }

    @Override
    public int publish(EventChange change) {
        // TODO [A3-OB-01] Fan out the change through explicit EventObserver callbacks.
        // Use the A2 notification service to reach the adapters. Criteria: send once per registered
        // channel, never for a different event or a removed subscriber. Who owns the subscriber list?
        throw CampusException.incomplete("A3-OB-01");
    }

    @Override
    public int observerCount(long eventId) {
        // TODO [A3-OB-01] Inspect live registrations for the Explorer without delivery.
        throw CampusException.incomplete("A3-OB-01");
    }
}
