package com.campushub.service;

import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Notification;
import com.campushub.domain.Participant;
import com.campushub.patterns.structural.adapter.NotificationChannels;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import com.campushub.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.time.Clock;

@Service
public class NotificationService {
    private final NotificationChannels channels;
    private final NotificationRepository deliveries;
    private final Clock clock;

    public NotificationService(NotificationChannels channels, NotificationRepository deliveries, Clock clock) {
        this.channels = channels;
        this.deliveries = deliveries;
        this.clock = clock;
    }

    public Notification send(Event event, Participant participant, Channel channel, String subject, String body) {
        var receipt = channels.send(channel, new Notice(participant.getEmail(), participant.getPhone(), subject, body));
        return deliveries.save(new Notification(event.getId(), participant.getName(), receipt.channel(), subject,
                body, receipt.reference(), clock.instant()));
    }
}
