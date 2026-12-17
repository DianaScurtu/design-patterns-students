package com.campushub.service;

import com.campushub.domain.AddOn;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.patterns.structural.decorator.OptionalServices;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Set;

@Service
public class BookingPricingService {
    private final OptionalServices optionalServices;

    public BookingPricingService(OptionalServices optionalServices) { this.optionalServices = optionalServices; }

    public PriceBreakdown quote(Event event, Participant participant, Set<AddOn> addons) {
        return decorate("STANDARD", event.getBasePrice(), event.getBasePrice(), addons);
    }

    public PriceBreakdown decorate(String policy, BigDecimal base, BigDecimal discounted, Set<AddOn> addons) {
        var price = optionalServices.price(discounted, addons);
        return new PriceBreakdown(policy, base, base.subtract(discounted), discounted, price.addons(), price.total());
    }
}
