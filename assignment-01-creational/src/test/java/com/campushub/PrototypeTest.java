package com.campushub;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.campushub.domain.EventStatus;
import com.jayway.jsonpath.JsonPath;

import jakarta.persistence.EntityManager;

import static org.hamcrest.Matchers.contains;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("assignment")
class PrototypeTest {
	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private static final String SOURCE = """
			{
				"type":"CONFERENCE",
				"format":"ONLINE",
				"title":"New edition",
				"organizer":"Students",
				"startsAt":"2032-05-04T10:00:00",
				"capacity":12,
				"basePrice":10.00,
				"location":"Virtual campus",
				"description":"Event description",
				"tags":["tag1", "tag2", "tag3"]
			}
			""";

	private String createSource() throws Exception {
		MvcResult result = mvc.perform(post("/api/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(SOURCE))
				.andExpect(status().isCreated())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.id").toString();
	}

	@Test
	void copyPreservesConfigurationAndIsPersistedIndependently() throws Exception {
		String sourceId = createSource();

		MvcResult result = mvc.perform(post("/api/events/{id}/duplicate", sourceId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isCreated())
				.andReturn();

		String copyId = JsonPath.read(result.getResponse().getContentAsString(), "$.id").toString();
		assertThat(copyId).isNotEqualTo(sourceId);

		mvc.perform(get("/api/events/{id}", copyId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(copyId))
				.andExpect(jsonPath("$.type").value("CONFERENCE"))
				.andExpect(jsonPath("$.format").value("ONLINE"))
				.andExpect(jsonPath("$.title").value("New edition (copy)"))
				.andExpect(jsonPath("$.organizer").value("Students"))
				.andExpect(jsonPath("$.startsAt").value("2032-05-04T10:00:00"))
				.andExpect(jsonPath("$.capacity").value(12))
				.andExpect(jsonPath("$.basePrice").value(10.0))
				.andExpect(jsonPath("$.location").value("Virtual campus"))
				.andExpect(jsonPath("$.description").value("Event description"))
				.andExpect(jsonPath("$.tags", contains("tag1", "tag2", "tag3")))
				.andExpect(jsonPath("$.status").value("SCHEDULED"))
				.andExpect(jsonPath("$.track").value("Talks and panels"))
				.andExpect(jsonPath("$.resources.venue.label").value("Virtual meeting room"))
				.andExpect(jsonPath("$.resources.venue.format").value("ONLINE"))
				.andExpect(jsonPath("$.resources.attendance.label").value("Online check-in"))
				.andExpect(jsonPath("$.resources.attendance.format").value("ONLINE"))
				.andExpect(jsonPath("$.resources.materials.label").value("Digital materials"))
				.andExpect(jsonPath("$.resources.materials.format").value("ONLINE"));
	}

	@ParameterizedTest
	@CsvSource({ "{}", "{\"title\": \"\"}" })
	void omittedAndBlankTitlesUseADefault(String title) throws Exception {
		String sourceId = createSource();
		mvc.perform(post("/api/events/{id}/duplicate", sourceId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(title))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("New edition (copy)"));
	}

	@Test
	void defaultTitleIsShortenedToTheSupportedLimit() throws Exception {
		String longTitle = "a".repeat(120);
		String source = SOURCE.replace("New edition", longTitle);
		MvcResult sourceResult = mvc.perform(post("/api/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(source))
				.andExpect(status().isCreated())
				.andReturn();
		String sourceId = JsonPath.read(sourceResult.getResponse().getContentAsString(), "$.id").toString();

		MvcResult copyResult = mvc.perform(post("/api/events/{id}/duplicate", sourceId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isCreated())
				.andReturn();

		String copyTitle = JsonPath.read(copyResult.getResponse().getContentAsString(), "$.title");
		assertThat(copyTitle).isEqualTo("a".repeat(113) + " (copy)");
		assertThat(copyTitle).hasSize(120);
	}

	@Test
	void copiedCancelledEventIsScheduled() throws Exception {
		String sourceId = createSource();

		// Force source event status to CANCELLED
		jdbc.update("UPDATE campus_events SET status = ? WHERE id = ?", EventStatus.CANCELLED.name(), sourceId);
		mvc.getDispatcherServlet().getWebApplicationContext().getBean(EntityManager.class).clear();

		mvc.perform(get("/api/events/{id}", sourceId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));
		mvc.perform(post("/api/events/{id}/duplicate", sourceId)
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("SCHEDULED"));
	}
}
