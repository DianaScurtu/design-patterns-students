package com.campushub.controller;

import com.campushub.domain.AddOn;
import com.campushub.domain.Channel;
import com.campushub.dto.BookingContracts.BookingRequest;
import com.campushub.exception.CampusException;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.service.EventSubscriptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/explorer")
class BehavioralExplorerController {
    private final ReservationFacade reservations;
    private final EventSubscriptions subscriptions;

    BehavioralExplorerController(ReservationFacade reservations, EventSubscriptions subscriptions) {
        this.reservations = reservations;
        this.subscriptions = subscriptions;
    }

    @GetMapping("/A3-ST")
    Object strategy() { return reservations.quote(new BookingRequest(2L, 1L, Set.of(AddOn.CERTIFICATE), Channel.EMAIL)); }

    @GetMapping("/A3-OB")
    Object observer() { return subscriptions.demo(); }

    @GetMapping("/A3-CR")
    Object chain() {
        try {
            reservations.validateDraft(new BookingRequest(4L, 4L, Set.of(), Channel.EMAIL));
            return Map.of("outcome", "passed");
        } catch (CampusException error) {
            if (error.status().is5xxServerError()) throw error;
            return Map.of("outcome", "rejected", "firstFailure", error.code(), "fields", error.fields());
        }
    }
}
