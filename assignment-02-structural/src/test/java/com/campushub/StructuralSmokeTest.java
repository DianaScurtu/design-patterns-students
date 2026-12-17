package com.campushub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StructuralSmokeTest {
    @Autowired MockMvc mvc;

    @Test
    void registersParticipantUsingTheProvidedDirectory() throws Exception {
        mvc.perform(post("/api/participants").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Casey","email":"casey@example.test","phone":"+15550100101","category":"GUEST"}
                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    void showsBaselineOutlineAndReservationHistory() throws Exception {
        mvc.perform(get("/api/events/2/agenda/outline")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Morning sessions"));
        mvc.perform(get("/api/participants")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("STUDENT"));
        mvc.perform(get("/api/reservations")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].confirmationReference").isArray());
    }
}
