package com.campushub.patterns.creational.factorymethod;

import com.campushub.domain.EventType;
import org.springframework.stereotype.Component;

@Component
class HackathonCreator extends EventCreator {
    public EventType type() { return EventType.HACKATHON; }
    protected EventProduct createProduct() { return new HackathonProgram(); }
}

record HackathonProgram() implements EventProduct {
    public String track() { return "Team challenge"; }
}
