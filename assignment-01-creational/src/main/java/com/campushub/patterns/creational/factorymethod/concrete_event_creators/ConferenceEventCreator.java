package com.campushub.patterns.creational.factorymethod.concrete_event_creators;

import com.campushub.domain.EventType;
import com.campushub.patterns.creational.factorymethod.EventCreator;
import com.campushub.patterns.creational.factorymethod.EventProduct;
import com.campushub.patterns.creational.factorymethod.concrete_products.ConferenceEventProduct;
import org.springframework.stereotype.Component;

@Component
public class ConferenceEventCreator extends EventCreator {

    @Override
    public EventType type() {
        return EventType.CONFERENCE;
    }

    @Override
    protected EventProduct createProduct() {
        return new ConferenceEventProduct();
    }
}
