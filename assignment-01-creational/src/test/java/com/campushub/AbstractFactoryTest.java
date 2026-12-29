package com.campushub;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("assignment")
class AbstractFactoryTest {
	@Autowired
	MockMvc mvc;

	@ParameterizedTest
	@CsvSource({ "ONLINE,Virtual meeting room,Online check-in,Digital materials",
			"PHYSICAL,Campus room,On-site check-in desk,Printed welcome pack" })
	void returnsMatchingResourceLabels(String format, String venue, String attendance, String materials)
			throws Exception {
		mvc.perform(get("/api/events/resources").param("format", format))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.venue.label").value(venue))
				.andExpect(jsonPath("$.attendance.label").value(attendance))
				.andExpect(jsonPath("$.materials.label").value(materials));
	}

	@ParameterizedTest
	@CsvSource({ "ONLINE", "PHYSICAL" })
	void createdEventUsesThePreviewedResourceFamily(String format) throws Exception {
		String preview = mvc.perform(get("/api/events/resources").param("format", format))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		String created = mvc.perform(post("/api/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"type":"CONFERENCE","format":"%s","title":"New edition","organizer":"Students",
						"startsAt":"2032-05-04T10:00:00","capacity":12}
						""".formatted(format)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		for (String resource : List.of("venue", "attendance", "materials")) {
			assertThat(com.jayway.jsonpath.JsonPath.<String>read(created,
					"$.resources." + resource + ".label"))
					.isEqualTo(com.jayway.jsonpath.JsonPath.<String>read(preview,
							"$." + resource + ".label"));
			assertThat(com.jayway.jsonpath.JsonPath.<String>read(created,
					"$.resources." + resource + ".format"))
					.isEqualTo(com.jayway.jsonpath.JsonPath.<String>read(preview,
							"$." + resource + ".format"));
		}
	}
}
