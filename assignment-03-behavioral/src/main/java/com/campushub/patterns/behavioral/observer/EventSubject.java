package com.campushub.patterns.behavioral.observer;

import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.domain.Subscription;

public interface EventSubject {
    Subscription subscribe(Event event, Participant participant, Channel channel);
    void unsubscribe(Event event, Participant participant, Channel channel);
    int publish(EventChange change);
    int observerCount(long eventId);
}
