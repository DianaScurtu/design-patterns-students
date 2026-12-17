package com.campushub;

import com.campushub.domain.AddOn;
import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Notification;
import com.campushub.domain.Participant;
import com.campushub.dto.BookingContracts.BookingRequest;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.repository.EventRepository;
import com.campushub.repository.ParticipantRepository;
import com.campushub.service.BookingLedger;
import com.campushub.service.BookingPricingService;
import com.campushub.service.BookingValidation;
import com.campushub.service.NotificationService;
import com.campushub.service.ReservationContext;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class FacadeCoordinationTest {
    @Test
    void baselineFacadeStillDelegatesToEachSubsystem() {
        var events = mock(EventRepository.class);
        var participants = mock(ParticipantRepository.class);
        var validation = mock(BookingValidation.class);
        var pricing = mock(BookingPricingService.class);
        var ledger = mock(BookingLedger.class);
        var delivery = mock(NotificationService.class);
        var facade = new ReservationFacade(events, participants, validation, pricing, ledger, delivery, Clock.systemUTC());
        var event = mock(Event.class);
        var person = mock(Participant.class);
        var receipt = mock(Notification.class);
        var addons = Set.of(AddOn.CERTIFICATE);
        when(events.lockById(2L)).thenReturn(Optional.of(event));
        when(participants.findById(3L)).thenReturn(Optional.of(person));
        when(event.getTitle()).thenReturn("Example");
        when(event.getId()).thenReturn(2L);
        when(person.getId()).thenReturn(3L);
        when(pricing.quote(event, person, addons)).thenReturn(
                new PriceBreakdown("STANDARD", BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, List.of(), BigDecimal.TEN));
        when(delivery.send(eq(2L), eq(person), eq(Channel.EMAIL), anyString(), anyString())).thenReturn(receipt);
        when(receipt.getReference()).thenReturn("receipt");
        when(ledger.record(any())).thenAnswer(call -> {
            var booking = call.getArgument(0, com.campushub.domain.Booking.class);
            // A persisted booking has an identity; simulate that boundary without the current assignment's services.
            org.springframework.test.util.ReflectionTestUtils.setField(booking, "id", 1L);
            return booking;
        });
        var result = facade.reserve(new BookingRequest(2L, 3L, addons, Channel.EMAIL));
        assertThat(result.confirmationReference()).isEqualTo("receipt");
        var order = inOrder(validation, pricing, delivery, ledger);
        order.verify(validation).validate(new ReservationContext(event, person, addons));
        order.verify(pricing).quote(event, person, addons);
        order.verify(delivery).send(eq(2L), eq(person), eq(Channel.EMAIL), anyString(), anyString());
        order.verify(ledger).record(any());
    }
}
