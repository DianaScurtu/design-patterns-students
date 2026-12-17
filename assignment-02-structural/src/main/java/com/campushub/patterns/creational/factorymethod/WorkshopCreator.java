package com.campushub.patterns.creational.factorymethod;

import com.campushub.domain.EventType;
import org.springframework.stereotype.Component;

@Component
class WorkshopCreator extends EventCreator {
    public EventType type() { return EventType.WORKSHOP; }
    protected EventProduct createProduct() { return new WorkshopProgram(); }
}

record WorkshopProgram() implements EventProduct {
    public String track() { return "Hands-on lab"; }
}
