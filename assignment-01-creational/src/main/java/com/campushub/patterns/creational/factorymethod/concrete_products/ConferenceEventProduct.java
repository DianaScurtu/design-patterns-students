package com.campushub.patterns.creational.factorymethod.concrete_products;

import com.campushub.patterns.creational.factorymethod.EventProduct;

public class ConferenceEventProduct implements EventProduct {
    @Override
    public String track() {
        return "Talks and panels";
    }
}
