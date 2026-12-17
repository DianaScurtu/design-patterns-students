package com.campushub.patterns.structural.composite;

import java.util.List;
import java.util.stream.Collectors;

record AgendaGroup(long id, String title, String description, List<AgendaNode> children) implements AgendaNode {
    AgendaGroup {
        children = List.copyOf(children);
    }

    public boolean group() { return true; }
    public int durationMinutes() { return children.stream().mapToInt(AgendaNode::durationMinutes).sum(); }
    public int activityCount() { return children.stream().mapToInt(AgendaNode::activityCount).sum(); }

    public String describe() {
        String program = children.stream().map(AgendaNode::describe).collect(Collectors.joining("; "));
        return program.isEmpty() ? description : description + " [" + program + "]";
    }
}
