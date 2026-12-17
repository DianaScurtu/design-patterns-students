package com.campushub.patterns.creational.factorymethod;

import com.campushub.domain.EventType;
import org.springframework.stereotype.Component;

@Component
class ConferenceCreator extends EventCreator {
    public EventType type() { return EventType.CONFERENCE; }
    protected EventProduct createProduct() { return new ConferenceProgram(); }
}

record ConferenceProgram() implements EventProduct {
    public String track() { return "Talks and panels"; }
}
