package com.campushub;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("assignment")
class FactoryTest {
	@Autowired
	MockMvc mvc;

	@Test
	void unknownEventTypeIsBadRequest() throws Exception {
		mvc.perform(post("/api/events").contentType("application/json").content("""
				{"type":"UNKNOWN","format":"ONLINE","title":"New edition","organizer":"Students",
				 "startsAt":"2032-05-04T10:00:00","capacity":12}
				"""))
				.andExpect(status().isBadRequest());
	}
}
