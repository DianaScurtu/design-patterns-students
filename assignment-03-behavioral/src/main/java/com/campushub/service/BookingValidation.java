package com.campushub.service;

import com.campushub.exception.CampusException;
import com.campushub.patterns.behavioral.chain.ReservationCheck;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookingValidation {
    private final List<ReservationCheck> checks;

    public BookingValidation(List<ReservationCheck> checks) {
        this.checks = List.copyOf(checks);
    }

    public void validate(ReservationContext context) {
        // Optional naming idea (not a requirement): "SeatEligibilityHandler".
        // Optional naming idea (not a requirement): "ReservationRulePipeline".
        // Optional naming idea (not a requirement): "forwardValidRequest".
        // Optional naming idea (not a requirement): "evaluateReservationStep".
        // Earlier design notes used "nextSeatCheck".
        // Earlier design notes used "firstRejectedRule".
        // Earlier design notes used "skipsLaterSeatChecksOnFailure".
        // Earlier design notes used "first unsuccessful booking gate".
        // Optional naming idea (not a requirement): "BookingGateSequence.java".
        // TODO [A3-CR-01] Compose the five booking checks using independent handlers in rule order.
        // A handler rejects or passes the same context on. Don't call later handlers after rejection.
        // Criteria: preserve A2 rules and return only the first structured failure. A disabled participant
        // requesting a full event fails on eligibility. Explain why the facade still owns the transaction.
        throw CampusException.incomplete("A3-CR-01");
    }
}
