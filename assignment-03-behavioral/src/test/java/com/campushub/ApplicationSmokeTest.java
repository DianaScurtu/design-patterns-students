package com.campushub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApplicationSmokeTest {
    @Autowired MockMvc mvc;

    @Test
    void showsSeededEventsAndDashboard() throws Exception {
        mvc.perform(get("/api/events").param("q", "java design"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Design Patterns Workshop"))
                .andExpect(jsonPath("$[0].resources.venue.format").value("ONLINE"));
        mvc.perform(get("/api/dashboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.recentEvents").isArray());
    }

    @Test
    void servesUiAndBootstrapLocally() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("CampusHub")));
        mvc.perform(get("/webjars/bootstrap/5.3.8/css/bootstrap.min.css")).andExpect(status().isOk());
        mvc.perform(get("/webjars/bootstrap-icons/1.13.1/font/bootstrap-icons.css")).andExpect(status().isOk());
        mvc.perform(get("/webjars/bootstrap-icons/1.13.1/font/fonts/bootstrap-icons.woff2")).andExpect(status().isOk());
    }

    @Test
    void returnsStructuredErrors() throws Exception {
        mvc.perform(get("/api/events/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(get("/api/events").param("type", "OTHER")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.type").exists());
    }
}
