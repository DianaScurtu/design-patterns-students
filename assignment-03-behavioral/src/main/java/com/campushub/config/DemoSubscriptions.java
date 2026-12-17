package com.campushub.config;

import com.campushub.domain.Channel;
import com.campushub.domain.Notification;
import com.campushub.domain.Subscription;
import com.campushub.repository.EventRepository;
import com.campushub.repository.NotificationRepository;
import com.campushub.repository.ParticipantRepository;
import com.campushub.repository.SubscriptionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
@Order(3)
class DemoSubscriptions implements ApplicationRunner {
    private final EventRepository events;
    private final ParticipantRepository participants;
    private final SubscriptionRepository subscriptions;
    private final NotificationRepository notifications;

    DemoSubscriptions(EventRepository events, ParticipantRepository participants, SubscriptionRepository subscriptions,
                      NotificationRepository notifications) {
        this.events = events;
        this.participants = participants;
        this.subscriptions = subscriptions;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (subscriptions.count() != 0) return;
        var event = events.findAllByOrderByIdAsc().get(1);
        var people = participants.findAllByOrderByIdAsc();
        subscriptions.save(new Subscription(event, people.getFirst(), Channel.EMAIL));
        subscriptions.save(new Subscription(event, people.get(1), Channel.SMS));
        notifications.save(new Notification(event.getId(), people.getFirst().getName(), Channel.EMAIL,
                "Event location changed", "An earlier location update assigned this edition to Engineering Hall.",
                "mail-demo-location", Instant.parse("2032-04-04T10:00:00Z")));
    }
}
