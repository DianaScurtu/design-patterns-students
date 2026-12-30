package com.campushub;

import com.campushub.domain.*;
import com.campushub.dto.BookingContracts.*;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.repository.*;
import com.campushub.service.*;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:campushub-acceptance;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(FixedCourseClock.class)
@Transactional
@Tag("assignment")
class FacadeTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	BookingRepository bookings;
	@Autowired
	NotificationRepository notifications;
	@Autowired
	EventRepository events;
	@Autowired
	ParticipantRepository participants;

	@Test
	void previewPreviewsAndHasNoSideEffect() throws Exception {
		var entries = bookings.count();
		var deliveries = notifications.count();
		mvc.perform(get("/api/explorer/A2-FA")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.basePrice").value(100.00))
				.andExpect(jsonPath("$.addons").isArray())
				.andExpect(jsonPath("$.addons[0].description").value("Certificate"))
				.andExpect(jsonPath("$.addons[0].amount").value(5.00))
				.andExpect(jsonPath("$.total").value(105.00));
		assertThat(bookings.count()).isEqualTo(entries);
		assertThat(notifications.count()).isEqualTo(deliveries);
	}

	@Test
	void reservationStepsAreCalledInOrder() throws Exception {
		var validation = Mockito.mock(BookingValidation.class);

		var pricing = Mockito.mock(BookingPricingService.class);
		when(pricing.quote(Mockito.any(), Mockito.any(), Mockito.any()))
				.thenReturn(new PriceBreakdown("STANDARD", new BigDecimal("100.00"), new BigDecimal("0.00"),
						new BigDecimal("100.00"), List.of(), new BigDecimal("100.00")));

		var notifs = Mockito.mock(NotificationService.class);
		var notif = Mockito.mock(Notification.class);
		when(notif.getReference()).thenReturn("sms-42");
		when(notifs.send(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
				.thenReturn(notif);

		var ledger = Mockito.mock(BookingLedger.class);
		when(ledger.record(Mockito.any())).thenAnswer(i -> {
			var bookingMock = Mockito.mock(Booking.class);
			var eventMock = Mockito.mock(Event.class);
			when(eventMock.getId()).thenReturn(42L);
			when(bookingMock.getEvent()).thenReturn(eventMock);
			when(bookingMock.getParticipant()).thenReturn(Mockito.mock(Participant.class));
			return bookingMock;
		});

		var facade = new ReservationFacade(events,
				participants, validation, pricing, ledger, notifs,
				Mockito.mock(Clock.class));

		var inOrder = inOrder(validation, pricing, notifs, ledger);

		facade.reserve(new BookingRequest(2L, 3L, Set.of(), Channel.SMS));

		inOrder.verify(validation).validate(Mockito.any());
		inOrder.verify(pricing).quote(Mockito.any(), Mockito.any(), Mockito.any());
		inOrder.verify(notifs).send(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
		inOrder.verify(ledger).record(Mockito.any());
	}
}
