package com.campushub.patterns.structural.composite;

import java.util.List;

record AgendaActivity(long id, String title, String description, int durationMinutes) implements AgendaNode {
    public boolean group() { return false; }
    public int activityCount() { return 1; }
    public List<AgendaNode> children() { return List.of(); }
    public String describe() { return title + " (" + durationMinutes + " min)"; }
}
