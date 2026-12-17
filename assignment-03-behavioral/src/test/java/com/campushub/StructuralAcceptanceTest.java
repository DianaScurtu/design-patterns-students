package com.campushub;

import com.campushub.domain.AddOn;
import com.campushub.domain.Channel;
import com.campushub.patterns.structural.adapter.EmailAdapter;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailDraft;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailTicket;
import com.campushub.patterns.structural.adapter.SimulatedSmsProvider;
import com.campushub.patterns.structural.adapter.SmsAdapter;
import com.campushub.patterns.structural.decorator.OptionalServices;
import com.campushub.repository.BookingRepository;
import com.campushub.repository.NotificationRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:campushub-acceptance;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(FixedCourseClock.class)
@Transactional
class StructuralAcceptanceTest {
    @Autowired MockMvc mvc;
    @Autowired OptionalServices optionalServices;
    @Autowired BookingRepository bookings;
    @Autowired NotificationRepository notifications;

    @Test
    void translatesBothIncompatibleProviderCalls() {
        var notice = new Notice("ana@example.test", "+15550100042", "Confirmed", "See you there");
        var email = mock(SimulatedEmailProvider.class);
        var sms = mock(SimulatedSmsProvider.class);
        var expectedDraft = new EmailDraft(notice.email(), notice.subject(), notice.body());
        when(email.submit(expectedDraft)).thenReturn(new EmailTicket("m-42"));
        when(sms.push(notice.phone(), "Confirmed: See you there")).thenReturn(42L);
        assertThat(new EmailAdapter(email).deliver(notice).reference()).isEqualTo("m-42");
        assertThat(new SmsAdapter(sms).deliver(notice).channel()).isEqualTo(Channel.SMS);
        verify(email).submit(expectedDraft);
        verify(sms).push(notice.phone(), "Confirmed: See you there");
    }

    @Test
    void stacksAddonsWithoutCombinationSubclasses() {
        BigDecimal base = new BigDecimal("40.00");
        var quote = optionalServices.price(base, Set.of(AddOn.MATERIALS, AddOn.CERTIFICATE, AddOn.CATERING));
        assertThat(quote.total()).isEqualByComparingTo("58.00");
        assertThat(quote.addons()).hasSize(3);
        assertThat(optionalServices.price(base, Set.of()).total()).isEqualByComparingTo("40.00");
    }

    @Test
    @Tag("assignment")
    void facadeCreatesOneReservationAndRejectsDuplicateBeforeDelivery() throws Exception {
        String body = """
                {"eventId":2,"participantId":3,"addons":["CERTIFICATE","MATERIALS"],"channel":"SMS"}
                """;
        long entries = bookings.count();
        long deliveries = notifications.count();
        mvc.perform(post("/api/reservations/quote").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.addons.length()").value(2));
        mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.confirmationReference", startsWith("sms-")));
        mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ALREADY_BOOKED"));
        assertThat(bookings.count()).isEqualTo(entries + 1);
        assertThat(notifications.count()).isEqualTo(deliveries + 1);
    }

    @Test
    void compositeRecursesAndReturnsEmptyTreeForUnscheduledProgram() throws Exception {
        mvc.perform(get("/api/events/2/agenda")).andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMinutes").value(135))
                .andExpect(jsonPath("$.activityCount").value(4))
                .andExpect(jsonPath("$.children[0].children[1].durationMinutes").value(60));
        mvc.perform(get("/api/events/3/agenda")).andExpect(status().isOk())
                .andExpect(jsonPath("$.activityCount").value(0));
        mvc.perform(post("/api/events/3/agenda").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Closing session\",\"minutes\":25}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.durationMinutes").value(25));
    }
}
