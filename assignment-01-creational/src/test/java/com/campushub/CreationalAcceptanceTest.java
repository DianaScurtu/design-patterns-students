package com.campushub;

import com.campushub.domain.Event;
import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;
import com.campushub.exception.CampusException;
import com.campushub.patterns.creational.builder.EventBuilder;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("assignment")
class CreationalAcceptanceTest {
    @Autowired MockMvc mvc;

    @ParameterizedTest
    @CsvSource({"WORKSHOP,Hands-on lab", "CONFERENCE,Talks and panels", "HACKATHON,Team challenge"})
    void persistsEachProductWithItsTrack(String type, String track) throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content("""
                {"type":"%s","format":"ONLINE","title":"  New edition  ","organizer":"Students",
                 "startsAt":"2032-05-04T10:00:00","capacity":12}
                """.formatted(type)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.type").value(type))
                .andExpect(jsonPath("$.track").value(track))
                .andExpect(jsonPath("$.title").value("New edition"))
                .andExpect(jsonPath("$.location").value("Virtual campus"))
                .andExpect(jsonPath("$.basePrice").value(0.0));
    }

    @ParameterizedTest
    @CsvSource({"ONLINE,Virtual meeting room", "PHYSICAL,Campus room"})
    void returnsMatchingResourceFamilies(String format, String venue) throws Exception {
        mvc.perform(get("/api/events/resources").param("format", format))
                .andExpect(status().isOk()).andExpect(jsonPath("$.venue.label").value(venue))
                .andExpect(jsonPath("$.venue.format").value(format))
                .andExpect(jsonPath("$.attendance.format").value(format))
                .andExpect(jsonPath("$.materials.format").value(format));
    }

    @Test
    void builderRejectsInvalidCallsAndSnapshotsInputs() {
        var startsAt = LocalDateTime.of(2031, 1, 12, 9, 0);
        assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
                "Title", "Organizers", startsAt, 0).build()).isInstanceOf(CampusException.class);
        assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
                "   ", "Organizers", startsAt, 10).build()).isInstanceOf(CampusException.class);
        var tags = new ArrayList<>(List.of(" Java ", "Java"));
        var builder = new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL, "Title", "Organizers", startsAt, 10)
                .tags(tags);
        tags.add("mutated");
        var configuration = builder.build();
        assertThat(configuration.tags()).containsExactly("Java");
        assertThat(configuration.location()).isEqualTo("Main campus");
        assertThat(configuration.basePrice()).isEqualByComparingTo("0.00");
    }

    @Test
    void prototypeUsesNewIdentityAndCopiesMutableTags() throws Exception {
        EventConfig config = new EventConfig(EventType.CONFERENCE, EventFormat.PHYSICAL, "Original", "Students",
                LocalDateTime.of(2031, 1, 12, 9, 0), 20, BigDecimal.TEN, "Main campus", "", List.of("First"));
        var resources = new ResourceFamily(new ResourceFamily.Venue(config.format(), "Room"),
                new ResourceFamily.Attendance(config.format(), "Desk"),
                new ResourceFamily.Materials(config.format(), "Pack"));
        Event original = new Event(config, "Talks", resources);
        Event copy = original.copyEdition("Copy");
        copy.addTag("Second");
        assertThat(copy.getId()).isNull();
        assertThat(copy.getTags()).containsExactly("First", "Second");
        assertThat(original.getTags()).containsExactly("First");
        mvc.perform(post("/api/events/1/duplicate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Next edition\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id", not(1)))
                .andExpect(jsonPath("$.title").value("Next edition"))
                .andExpect(jsonPath("$.tags[0]").value("Java"));
    }
}
