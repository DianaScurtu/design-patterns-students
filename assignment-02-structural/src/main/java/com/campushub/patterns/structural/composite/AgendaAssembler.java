package com.campushub.patterns.structural.composite;

import com.campushub.domain.AgendaEntry;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;
import java.util.List;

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
        // TODO [A2-CO-01] Turn the rows into groups and activities under synthetic root id 0.
        // A group contains AgendaNodes, including other groups. It delegates recursive totals and
        // descriptions to them; the service should not distinguish every concrete component.
        // Criteria: preserve order, count leaves only, support empty groups and reject orphan rows.
        // Reflection: why doesn't the number of immediate children give the number of activities?
        throw CampusException.incomplete("A2-CO-01");
    }
}
