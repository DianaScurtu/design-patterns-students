package com.campushub;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import com.campushub.patterns.creational.builder.EventBuilder;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import java.util.Collections;

import static org.assertj.core.api.Assertions.*;

@Tag("assignment")
class BuilderTest {

	@Test
	void validEventBuild() throws Exception {
		EventConfig config = new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, "  New edition  ", "Students",
				LocalDateTime.of(2032, 5, 4, 10, 0), 12)
				.price(new BigDecimal("10.00"))
				.location("Virtual campus")
				.description("Event description")
				.tags(List.of("tag1", "tag1", "tag1  ", "tag2", "tag3"))
				.build();

		assertThat(config.type()).isEqualTo(EventType.WORKSHOP);
		assertThat(config.format()).isEqualTo(EventFormat.ONLINE);
		assertThat(config.title()).isEqualTo("New edition");
		assertThat(config.organizer()).isEqualTo("Students");
		assertThat(config.startsAt()).isEqualTo(LocalDateTime.of(2032, 5, 4, 10, 0));
		assertThat(config.capacity()).isEqualTo(12);
		assertThat(config.basePrice()).isEqualByComparingTo(new BigDecimal("10.00"));
		assertThat(config.location()).isEqualTo("Virtual campus");
		assertThat(config.description()).isEqualTo("Event description");
		assertThat(config.tags()).containsExactly("tag1", "tag2", "tag3");
	}

	@ParameterizedTest
	@CsvSource({ "PHYSICAL,Main campus", "ONLINE,Virtual campus" })
	void validEventBuildWithDefaultValues(EventFormat format, String location) throws Exception {
		EventConfig config = new EventBuilder(EventType.CONFERENCE, format, "New edition", "Students",
				LocalDateTime.of(2032, 5, 4, 10, 0), 10)
				.build();

		assertThat(config.type()).isEqualTo(EventType.CONFERENCE);
		assertThat(config.format()).isEqualTo(format);
		assertThat(config.title()).isEqualTo("New edition");
		assertThat(config.organizer()).isEqualTo("Students");
		assertThat(config.startsAt()).isEqualTo(LocalDateTime.of(2032, 5, 4, 10, 0));
		assertThat(config.capacity()).isEqualTo(10);
		assertThat(config.basePrice()).isEqualByComparingTo(BigDecimal.ZERO);
		assertThat(config.location()).isEqualTo(location);
		assertThat(config.description()).isEqualTo("");
		assertThat(config.tags()).isEmpty();
	}

	@Test
	void nullRequiredFieldThrowException() throws Exception {
		assertThatThrownBy(() -> new EventBuilder(null, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).build())
				.isInstanceOf(CampusException.class);
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, null,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).build())
				.isInstanceOf(CampusException.class);
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", null, 10).build())
				.isInstanceOf(CampusException.class);
	}

	@ParameterizedTest
	@CsvSource(value = { "NULL", "''", "' '",
			"aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa"
					+ "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "a" }, nullValues = {
							"NULL" })
	void invalidTitleThrowException(String title) throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				title, "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).build())
				.isInstanceOf(CampusException.class);
	}

	@ParameterizedTest
	@CsvSource(value = { "NULL", "''", "' '",
			"aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa"
					+ "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "aaaaaaaaaa" + "a" }, nullValues = { "NULL" })
	void invalidOrganizerThrowException(String organizer) throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", organizer, LocalDateTime.of(2031, 1, 12, 9, 0), 10).build())
				.isInstanceOf(CampusException.class);
	}

	@ParameterizedTest
	@CsvSource({ "0", "-1", "10001" })
	void invalidCapacityThrowException(int capacity) throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), capacity).build())
				.isInstanceOf(CampusException.class);
	}

	@ParameterizedTest
	@CsvSource({ "-0.01", "100000000.00", "10.001" })
	void invalidBasePriceThrowException(String basePrice) throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).price(new BigDecimal(basePrice))
				.build())
				.isInstanceOf(CampusException.class);
	}

	@Test
	void invalidLocationThrowException() throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).location("a".repeat(151)).build())
				.isInstanceOf(CampusException.class);
	}

	@Test
	void invalidDescriptionThrowException() throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).description("a".repeat(1_001)).build())
				.isInstanceOf(CampusException.class);
	}

	static Stream<Arguments> invalidTagsProvider() {
		return Stream.of(
				Arguments.of(List.of("")),
				Arguments.of(List.of(" ")),
				Arguments.of(Collections.singletonList(null)),
				Arguments.of(List.of("a".repeat(33))),
				Arguments.of(List.of("valid", "")),
				Arguments.of(List.of("valid", " ")),
				Arguments.of(Arrays.asList("valid", null)),
				Arguments.of(List.of("valid", "a".repeat(33))),
				Arguments.of(List.of("valid1", "valid2", "valid3", "valid4", "valid5", "valid6", "valid7", "valid8",
						"valid9")));
	}

	@ParameterizedTest
	@MethodSource("com.campushub.BuilderTest#invalidTagsProvider")
	void invalidTagsThrowException(List<String> tags) throws Exception {
		assertThatThrownBy(() -> new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).tags(tags).build())
				.isInstanceOf(CampusException.class);
	}

	@Test
	void defensiveCopyOfTags() throws Exception {
		List<String> tags = Arrays.asList("tag1", "tag2", "tag3");
		EventBuilder builder = new EventBuilder(EventType.CONFERENCE, EventFormat.PHYSICAL,
				"Title", "Organizers", LocalDateTime.of(2031, 1, 12, 9, 0), 10).tags(tags);

		tags.set(0, "modified");
		EventConfig config = builder.build();
		assertThat(config.tags()).containsExactly("tag1", "tag2", "tag3");

		builder.tags(Arrays.asList("tag4", "tag5"));
		EventConfig config2 = builder.build();
		assertThat(config.tags()).containsExactly("tag1", "tag2", "tag3");
		assertThat(config2.tags()).containsExactly("tag4", "tag5");
	}
}
