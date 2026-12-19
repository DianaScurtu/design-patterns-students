package com.campushub.patterns.creational.factorymethod.concrete_products;

import com.campushub.patterns.creational.factorymethod.EventProduct;

public class HackathonEventProduct implements EventProduct {
    @Override
    public String track() {
        return "Team challenge";
    }
}
