package com.campushub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BehavioralSmokeTest {
    @Autowired MockMvc mvc;

    @Test
    void showsSeededNotificationCenterAndSubscriptionRoster() throws Exception {
        mvc.perform(get("/api/notifications").param("eventId", "2")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Event location changed"));
        mvc.perform(get("/api/events/2/subscriptions")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
