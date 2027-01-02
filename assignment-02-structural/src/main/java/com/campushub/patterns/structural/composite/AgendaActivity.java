package com.campushub.patterns.structural.composite;

import java.util.List;

record AgendaActivity(long id, String title, String description, int minutes) implements AgendaNode {
	public boolean group() {
		return false;
	}

	public int durationMinutes() {
		return minutes;
	}

	public int activityCount() {
		return 1;
	}

	public String describe() {
		return title + " (" + minutes + " min)";
	}

	public List<AgendaNode> children() {
		return List.of();
	}
}