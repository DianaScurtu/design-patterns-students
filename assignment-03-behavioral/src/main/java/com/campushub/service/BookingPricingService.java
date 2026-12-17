package com.campushub.service;

import com.campushub.domain.AddOn;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.patterns.structural.decorator.OptionalServices;
import com.campushub.patterns.behavioral.strategy.PricingStrategySelector;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Set;

@Service
public class BookingPricingService {
    private final OptionalServices optionalServices;

    private final PricingStrategySelector strategies;

    public BookingPricingService(OptionalServices optionalServices, PricingStrategySelector strategies) {
        this.optionalServices = optionalServices;
        this.strategies = strategies;
    }

    public PriceBreakdown quote(Event event, Participant participant, Set<AddOn> addons) {
        var base = strategies.price(event, participant);
        return decorate(base.policy(), event.getBasePrice(), base.amount(), addons);
    }

    public PriceBreakdown decorate(String policy, BigDecimal base, BigDecimal discounted, Set<AddOn> addons) {
        var price = optionalServices.price(discounted, addons);
        return new PriceBreakdown(policy, base, base.subtract(discounted), discounted, price.addons(), price.total());
    }
}
