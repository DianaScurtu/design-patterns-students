package com.campushub.patterns.creational.factorymethod.concrete_event_creators;

import com.campushub.domain.EventType;
import com.campushub.patterns.creational.factorymethod.EventCreator;
import com.campushub.patterns.creational.factorymethod.EventProduct;
import com.campushub.patterns.creational.factorymethod.concrete_products.WorkshopEventProduct;
import org.springframework.stereotype.Component;

@Component
public class WorkshopEventCreator extends EventCreator {

    @Override
    public EventType type() {
        return EventType.WORKSHOP;
    }

    @Override
    protected EventProduct createProduct() {
        return new WorkshopEventProduct();
    }
}
