package com.campushub.patterns.creational.factorymethod.concrete_event_creators;

import com.campushub.domain.EventType;
import com.campushub.patterns.creational.factorymethod.EventCreator;
import com.campushub.patterns.creational.factorymethod.EventProduct;
import com.campushub.patterns.creational.factorymethod.concrete_products.HackathonEventProduct;
import org.springframework.stereotype.Component;

@Component
public class HackathonEventCreator extends EventCreator {

    @Override
    public EventType type() {
        return EventType.HACKATHON;
    }

    @Override
    protected EventProduct createProduct() {
        return new HackathonEventProduct();
    }
}
