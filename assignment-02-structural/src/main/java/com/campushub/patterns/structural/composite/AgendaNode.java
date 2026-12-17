package com.campushub.patterns.structural.composite;

import java.util.List;

public interface AgendaNode {
    long id();
    String title();
    String description();
    String describe();
    boolean group();
    int durationMinutes();
    int activityCount();
    List<AgendaNode> children();
}
