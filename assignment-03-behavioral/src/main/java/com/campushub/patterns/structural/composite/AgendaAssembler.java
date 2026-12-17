package com.campushub.patterns.structural.composite;

import com.campushub.domain.AgendaEntry;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AgendaAssembler {
    public AgendaNode assemble(String title, List<AgendaEntry> entries) {
        Map<Long, List<AgendaEntry>> children = new HashMap<>();
        for (AgendaEntry entry : entries) {
            children.computeIfAbsent(entry.getParentId(), ignored -> new ArrayList<>()).add(entry);
        }
        var agenda = new AgendaGroup(0, title, "Agenda", branches(null, children));
        if (!children.isEmpty()) throw new IllegalStateException("Agenda has an orphan or a cycle");
        return agenda;
    }

    private List<AgendaNode> branches(Long parentId, Map<Long, List<AgendaEntry>> children) {
        List<AgendaEntry> rows = children.remove(parentId);
        if (rows == null) return List.of();
        return rows.stream().map(entry -> {
            if (entry.getMinutes() == null) {
                return (AgendaNode) new AgendaGroup(entry.getId(), entry.getTitle(), entry.getDescription(),
                        branches(entry.getId(), children));
            }
            return new AgendaActivity(entry.getId(), entry.getTitle(), entry.getDescription(), entry.getMinutes());
        }).toList();
    }
}
