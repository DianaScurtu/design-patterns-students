package com.campushub;

import com.campushub.domain.AddOn;
import com.campushub.dto.BookingContracts.PriceLine;
import com.campushub.patterns.structural.decorator.OptionalServices;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("assignment")
class DecoratorTest {
	@Autowired
	OptionalServices optionalServices;

	@Autowired
	MockMvc mvc;

	@Test
	void quoteContainsDetailedLinesInStableOrderAndCompleteTotal() throws Exception {
		var addons = Set.of(AddOn.CERTIFICATE, AddOn.CATERING, AddOn.MATERIALS);
		var quote = optionalServices.price(new BigDecimal("40.00"), addons);

		var lines = quote.addons();
		assertThat(lines).hasSize(3);

		List<String> descriptions = new ArrayList<>();
		List<BigDecimal> amounts = new ArrayList<>();
		for (PriceLine line : lines) {
			descriptions.add(line.description());
			amounts.add(line.amount());
		}
		assertThat(descriptions).containsExactly("Certificate", "Catering", "Printed materials");
		assertThat(amounts).containsExactly(new BigDecimal("5.00"), new BigDecimal("10.00"), new BigDecimal("3.00"));

		assertThat(quote.total()).isEqualByComparingTo("58.00");
		assertThat(quote.total())
				.isEqualByComparingTo(amounts.stream().reduce(new BigDecimal("40.00"), BigDecimal::add));
	}

	@Test
	void emptySelectionProducesNoLinesAndKeepsBaseTotal() throws Exception {
		var quote = optionalServices.price(new BigDecimal("40.00"), Set.of());

		var lines = quote.addons();
		assertThat(lines).isEmpty();
		assertThat(quote.total()).isEqualByComparingTo("40.00");
	}

	@Test
	void repeatedAddonInHttpRequestIsHandledAsOneSelection() throws Exception {
		String body = """
				{"eventId":2,"participantId":3,"addons":["CERTIFICATE","CERTIFICATE","MATERIALS"]}
				""";
		mvc.perform(post("/api/reservations/quote").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.basePrice").value(100.00))
				.andExpect(jsonPath("$.addons.length()").value(2))
				.andExpect(jsonPath("$.addons[0].description").value("Certificate"))
				.andExpect(jsonPath("$.addons[0].amount").value(5.00))
				.andExpect(jsonPath("$.addons[1].description").value("Printed materials"))
				.andExpect(jsonPath("$.addons[1].amount").value(3.00))
				.andExpect(jsonPath("$.total").value(108.00));
	}
}
