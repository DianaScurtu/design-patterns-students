package com.campushub;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.campushub.domain.AgendaEntry;
import com.campushub.patterns.structural.composite.AgendaAssembler;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("assignment")
class CompositeTest {
	@Test
	void emptyGroup() throws Exception {
		AgendaAssembler assembler = new AgendaAssembler();
		var agenda = assembler.assemble("Empty", List.of(
				agendaEntryMock(1L, 1L, null, "Group 1", "G1", null)));
		assertThat(agenda.durationMinutes()).isEqualTo(0);
		assertThat(agenda.activityCount()).isEqualTo(0);
		assertThat(agenda.children().get(0).group()).isTrue();
		assertThat(agenda.children().get(0).durationMinutes()).isEqualTo(0);
		assertThat(agenda.children().get(0).activityCount()).isEqualTo(0);
	}

	@Test
	void recursiveDescriptionAndEntryOrderAndSyntheticRoot() throws Exception {
		AgendaAssembler assembler = new AgendaAssembler();
		var agenda = assembler.assemble("Agenda", List.of(
				agendaEntryMock(4L, 1L, null, "Group 1", "G1", null),
				agendaEntryMock(5L, 1L, 4L, "Activity 1", "A1", 10),
				agendaEntryMock(3L, 1L, 4L, "Activity 2", "A2", 20),
				agendaEntryMock(1L, 1L, null, "Group 2", "G2", null),
				agendaEntryMock(2L, 1L, 1L, "Activity 3", "A3", 30),
				agendaEntryMock(6L, 1L, 4L, "Group 3", "G3", null)));
		assertThat(agenda.durationMinutes()).isEqualTo(60);
		assertThat(agenda.activityCount()).isEqualTo(3);
		assertThat(agenda.describe()).isEqualTo(
				"Agenda [Group 1 [Activity 1 (10 min); Activity 2 (20 min); Group 3 []]; Group 2 [Activity 3 (30 min)]]");
		assertThat(agenda.id()).isEqualTo(0);
		assertThat(agenda.title()).isEqualTo("Agenda");
		assertThat(agenda.children().get(0).id()).isEqualTo(4L);
		assertThat(agenda.children().get(1).id()).isEqualTo(1L);
	}

	@Test
	void rejectsOrphans() throws Exception {
		AgendaAssembler assembler = new AgendaAssembler();
		assertThatThrownBy(() -> assembler.assemble("Agenda", List.of(
				agendaEntryMock(1L, 1L, null, "Group 1", "G1", null),
				agendaEntryMock(2L, 1L, 99L, "Activity 1", "A1", 10))))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("orphan");
	}

	@Test
	void rejectsActivityParent() throws Exception {
		AgendaAssembler assembler = new AgendaAssembler();
		assertThatThrownBy(() -> assembler.assemble("Agenda", List.of(
				agendaEntryMock(1L, 1L, null, "Activity 1", "A1", 10),
				agendaEntryMock(2L, 1L, 1L, "Activity 2", "A2", 20))))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("orphan");
	}

	@Test
	void rejectsCycles() throws Exception {
		AgendaAssembler assembler = new AgendaAssembler();
		assertThatThrownBy(() -> assembler.assemble("Agenda", List.of(
				agendaEntryMock(1L, 1L, 2L, "Group 1", "G1", null),
				agendaEntryMock(2L, 1L, 1L, "Group 2", "G2", null))))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("cycle");
	}

	private AgendaEntry agendaEntryMock(Long id, Long eventId, Long parentId, String title, String description,
			Integer minutes) {
		var mock = mock(AgendaEntry.class);
		when(mock.getId()).thenReturn(id);
		when(mock.getParentId()).thenReturn(parentId);
		when(mock.getTitle()).thenReturn(title);
		when(mock.getDescription()).thenReturn(description);
		when(mock.getMinutes()).thenReturn(minutes);
		return mock;

	}
}
