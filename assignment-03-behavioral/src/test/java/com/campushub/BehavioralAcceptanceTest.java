package com.campushub;

import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.domain.ParticipantCategory;
import com.campushub.exception.CampusException;
import com.campushub.patterns.behavioral.chain.ReservationCheck;
import com.campushub.patterns.behavioral.strategy.PricingStrategy;
import com.campushub.patterns.behavioral.strategy.PricingStrategySelector;
import com.campushub.repository.BookingRepository;
import com.campushub.repository.NotificationRepository;
import com.campushub.service.BookingValidation;
import com.campushub.service.ReservationContext;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:campushub-acceptance;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(FixedCourseClock.class)
@Transactional
@Tag("assignment")
class BehavioralAcceptanceTest {
    @Autowired MockMvc mvc;
    @Autowired(required = false) List<PricingStrategy> strategies = List.of();
    @Autowired BookingRepository bookings;
    @Autowired NotificationRepository notifications;

    @ParameterizedTest
    @CsvSource({"STUDENT,15,STUDENT,32.01", "STAFF,15,EARLY_BIRD,34.01", "GUEST,15,EARLY_BIRD,34.01",
                "STAFF,14,STAFF,36.01", "GUEST,14,STANDARD,40.01"})
    void selectsOnePolicyWithUtcBoundaryAndRoundsOnce(ParticipantCategory category, int day, String policy, String amount) {
        Clock clock = Clock.fixed(Instant.parse("2032-05-01T22:00:00Z"), ZoneOffset.UTC);
        var event = mock(Event.class);
        var person = mock(Participant.class);
        when(event.getStartsAt()).thenReturn(LocalDateTime.of(2032, 5, day, 9, 0));
        when(event.getBasePrice()).thenReturn(new BigDecimal("40.01"));
        when(person.getCategory()).thenReturn(category);
        var selected = new PricingStrategySelector(strategies, clock).price(event, person);
        assertThat(selected.policy()).isEqualTo(policy);
        assertThat(selected.amount()).isEqualByComparingTo(amount);
    }

    @Test
    void decoratesAfterApplyingStudentPolicy() throws Exception {
        mvc.perform(post("/api/reservations/quote").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":2,\"participantId\":1,\"addons\":[\"CERTIFICATE\",\"CATERING\"]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.policy").value("STUDENT"))
                .andExpect(jsonPath("$.discount").value(20.0))
                .andExpect(jsonPath("$.total").value(95.0));
    }

    @Test
    void subscriptionAndUnsubscriptionControlDeliveries() throws Exception {
        var count = notifications.count();
        String person = "{\"participantId\":3,\"channel\":\"SMS\"}";
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(post("/api/events/3/subscriptions").contentType(MediaType.APPLICATION_JSON).content(person))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.channel").value("SMS"));
        }
        mvc.perform(get("/api/events/3/subscriptions")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(patch("/api/events/3").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Library Hub\",\"startsAt\":\"2032-06-01T10:00:00\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.notificationsSent").value(1));
        mvc.perform(get("/api/notifications").param("eventId", "3")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].channel").value("SMS"))
                .andExpect(jsonPath("$[0].subject").value("Event schedule changed"));
        mvc.perform(delete("/api/events/3/subscriptions").param("participantId", "3").param("channel", "SMS"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/events/3/cancel")).andExpect(status().isOk())
                .andExpect(jsonPath("$.event.status").value("CANCELLED"))
                .andExpect(jsonPath("$.notificationsSent").value(0));
        assertThat(notifications.count()).isEqualTo(count + 1);
    }

    @Test
    void chainStopsAtFirstFailureAndDoesNotBook() throws Exception {
        ReservationCheck first = context -> { throw CampusException.invalid("participantId", "Test rejection"); };
        var second = mock(ReservationCheck.class);
        var context = new ReservationContext(mock(Event.class), mock(Participant.class), Set.of());
        assertThatThrownBy(() -> new BookingValidation(List.of(first, second)).validate(context))
                .isInstanceOf(CampusException.class);
        verifyNoInteractions(second);
        var count = bookings.count();
        mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":4,\"participantId\":4}"))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("NOT_ELIGIBLE"));
        mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":4,\"participantId\":3}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("EVENT_FULL"));
        mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":1,\"participantId\":3,\"addons\":[\"CATERING\"]}"))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("CATERING_ONSITE_ONLY"));
        assertThat(bookings.count()).isEqualTo(count);
    }
}
