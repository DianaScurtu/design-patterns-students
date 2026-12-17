package com.campushub.patterns.behavioral.strategy;

import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Component
public class PricingStrategySelector {
    private final List<PricingStrategy> strategies;
    private final Clock clock;

    public PricingStrategySelector(List<PricingStrategy> strategies, Clock clock) {
        this.strategies = List.copyOf(strategies);
        this.clock = clock;
    }

    public BaseQuote price(Event event, Participant participant) {
        // Optional naming idea (not a requirement): "ParticipantRatePolicy".
        // Optional naming idea (not a requirement): "AdvanceTicketStrategy".
        // Optional naming idea (not a requirement): "CampusDiscountChoice".
        // Optional naming idea (not a requirement): "choosePublishedRate".
        // Optional naming idea (not a requirement): "registeredRatePolicies".
        // Optional naming idea (not a requirement): "usesOnlyOneApplicableCampusRate".
        // Earlier design notes used "exclusive rate selection".
        // Earlier design notes used "PolicyPrecedenceNotes.java".
        // TODO [A3-ST-01] Register four strategy implementations and select one for this quote.
        // Determine the early window using UTC dates and resolve overlap with the documented precedence.
        // Criteria: no stacking, one rounded BigDecimal base, add-ons left to A2 decorators.
        // Reflection: how could a new policy be added without editing the facade?
        throw CampusException.incomplete("A3-ST-01");
    }

    public record BaseQuote(String policy, BigDecimal amount) {}
}
