package com.campushub.patterns.structural.facade;

import com.campushub.dto.BookingContracts.BookingRequest;
import com.campushub.dto.BookingContracts.BookingView;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.exception.CampusException;
import com.campushub.repository.EventRepository;
import com.campushub.repository.ParticipantRepository;
import com.campushub.service.BookingLedger;
import com.campushub.service.BookingPricingService;
import com.campushub.service.BookingValidation;
import com.campushub.service.NotificationService;
import com.campushub.service.ReservationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.Set;

@Service
public class ReservationFacade {
    private final EventRepository events;
    private final ParticipantRepository participants;
    private final BookingValidation validation;
    private final BookingPricingService pricing;
    private final BookingLedger ledger;
    private final NotificationService notifications;
    private final Clock clock;

    public ReservationFacade(EventRepository events, ParticipantRepository participants, BookingValidation validation,
                             BookingPricingService pricing, BookingLedger ledger, NotificationService notifications,
                             Clock clock) {
        this.events = events;
        this.participants = participants;
        this.validation = validation;
        this.pricing = pricing;
        this.ledger = ledger;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PriceBreakdown quote(BookingRequest request) {
        var context = load(request, false);
        return pricing.quote(context.event(), context.participant(), context.addons());
    }

    @Transactional
    public BookingView reserve(BookingRequest request) {
        // Optional naming idea (not a requirement): "BookingWorkflowGateway".
        // Optional naming idea (not a requirement): "ReservationServiceBoundary".
        // Optional naming idea (not a requirement): "completeSeatReservation".
        // Optional naming idea (not a requirement): "reservationSteps".
        // Earlier design notes used "one doorway into checkout".
        // Earlier design notes used "ReservationHandoffNotes.java".
        // TODO [A2-FA-01] Coordinate validation, pricing, confirmation and durable booking.
        // Use the existing services rather than reimplementing them here. Keep the event lock
        // across the check and write. Rejected requests must not leave a booking or a delivery.
        // Criteria: one reservation, a stored total and one channel receipt. Explain why the order matters.
        throw CampusException.incomplete("A2-FA-01");
    }

    @Transactional(readOnly = true)
    public PriceBreakdown preview() {
        // TODO [A2-FA-01] Wire a read-only trace to your facade. Preview a certificate at event 2 for participant 3.
        // This is a quote, not a live reservation; it must not write or send a confirmation.
        throw CampusException.incomplete("A2-FA-01");
    }

    private ReservationContext load(BookingRequest request, boolean lock) {
        long id = request.eventId();
        var event = (lock ? events.lockById(id) : events.findById(id))
                .orElseThrow(() -> CampusException.missing("Event", id));
        var participant = participants.findById(request.participantId())
                .orElseThrow(() -> CampusException.missing("Participant", request.participantId()));
        return new ReservationContext(event, participant, Set.copyOf(request.addons()));
    }
}
