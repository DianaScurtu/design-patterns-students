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
        // Optional naming idea (not a requirement): "AgendaBlockComponent".
        // Optional naming idea (not a requirement): "ProgramSessionBranch".
        // Optional naming idea (not a requirement): "rollUpProgramMinutes".
        // Earlier design notes used "describeAgendaBranch".
        // Earlier design notes used "nestedProgramItems".
        // Earlier design notes used "foldsNestedProgramDurations".
        // Earlier design notes used "program branch rollup".
        // TODO [A2-CO-01] Turn the rows into groups and activities under synthetic root
        // id 0. A group contains AgendaNodes, including other groups. It delegates
        // recursive totals and descriptions to them; the service should not distinguish
        // every concrete component. Criteria: preserve order, count leaves only,
        // support empty groups and reject orphan rows. Reflection: why doesn't the
        // number of immediate children give the number of activities?
        Map<Long, List<AgendaEntry>> entryByParentId = new HashMap<>();
        for (AgendaEntry entry : entries) {
            entryByParentId.computeIfAbsent(entry.getParentId(), k -> new ArrayList<>()).add(entry);
        }
        var agenda = new AgendaGroup(0, title, title, buildBranches(null, entryByParentId));
        if (!entryByParentId.isEmpty())
            throw new IllegalStateException("Agenda has an orphan or a cycle");
        return agenda;
    }

    private List<AgendaNode> buildBranches(Long parentId, Map<Long, List<AgendaEntry>> entryByParentId) {
        List<AgendaEntry> rows = entryByParentId.remove(parentId);
        if (rows == null)
            return List.of();
        return rows.stream().map(entry -> {
            if (entry.getMinutes() == null) {
                return (AgendaNode) new AgendaGroup(entry.getId(), entry.getTitle(), entry.getDescription(),
                        buildBranches(entry.getId(), entryByParentId));
            }
            return new AgendaActivity(entry.getId(), entry.getTitle(), entry.getDescription(), entry.getMinutes());
        }).toList();
    }
}
