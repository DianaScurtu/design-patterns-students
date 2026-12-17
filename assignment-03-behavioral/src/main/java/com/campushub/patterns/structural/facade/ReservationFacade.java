package com.campushub.patterns.structural.facade;

import com.campushub.domain.AddOn;
import com.campushub.domain.Booking;
import com.campushub.domain.Channel;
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
        // Hold one event lock across checks and insertion so two requests cannot claim the last seat.
        var context = load(request, true);
        validation.validate(context);
        var event = context.event();
        var participant = context.participant();
        PriceBreakdown price = pricing.quote(event, participant, context.addons());
        // This delivery is local database state. A real external send belongs after commit.
        var receipt = notifications.send(event.getId(), participant, request.channel(), "Reservation confirmed",
                "A seat is reserved for " + event.getTitle() + ".");
        return BookingView.of(ledger.record(new Booking(event, participant, context.addons(), price.total(),
                request.channel(), clock.instant(), receipt.getReference())));
    }

    @Transactional(readOnly = true)
    public PriceBreakdown preview() {
        var request = new BookingRequest(2L, 3L, Set.of(AddOn.CERTIFICATE), Channel.EMAIL);
        var context = load(request, false);
        // This structural trace uses the published base and never writes a booking or delivery.
        var base = context.event().getBasePrice();
        return pricing.decorate("STANDARD", base, base, context.addons());
    }

    @Transactional(readOnly = true)
    public void validateDraft(BookingRequest request) {
        validation.validate(load(request, false));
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
