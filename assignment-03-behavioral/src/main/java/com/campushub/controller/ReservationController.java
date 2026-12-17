package com.campushub.controller;

import com.campushub.dto.BookingContracts.BookingRequest;
import com.campushub.dto.BookingContracts.BookingView;
import com.campushub.dto.BookingContracts.ParticipantView;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.service.ParticipantDirectory;
import com.campushub.dto.BookingContracts.RegisterParticipant;
import com.campushub.service.BookingLedger;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class ReservationController {
    private final ReservationFacade reservations;
    private final BookingLedger ledger;
    private final ParticipantDirectory participants;

    public ReservationController(ReservationFacade reservations, BookingLedger ledger, ParticipantDirectory participants) {
        this.reservations = reservations;
        this.ledger = ledger;
        this.participants = participants;
    }

    @GetMapping("/api/participants")
    List<ParticipantView> participants() { return participants.list(); }

    @PostMapping("/api/participants")
    @ResponseStatus(HttpStatus.CREATED)
    ParticipantView register(@Valid @RequestBody RegisterParticipant body) { return participants.register(body); }

    @GetMapping("/api/reservations")
    List<BookingView> history() { return ledger.history(); }

    @PostMapping("/api/reservations/quote")
    PriceBreakdown quote(@Valid @RequestBody BookingRequest body) { return reservations.quote(body); }

    @PostMapping("/api/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    BookingView reserve(@Valid @RequestBody BookingRequest body) { return reservations.reserve(body); }
}
