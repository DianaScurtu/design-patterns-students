package com.campushub.service;

import com.campushub.domain.AgendaEntry;
import com.campushub.domain.Event;
import com.campushub.dto.AgendaContracts.AgendaItem;
import com.campushub.dto.AgendaContracts.NewAgendaItem;
import com.campushub.dto.AgendaContracts.OutlineRow;
import com.campushub.exception.CampusException;
import com.campushub.patterns.structural.composite.AgendaAssembler;
import com.campushub.patterns.structural.composite.AgendaNode;
import com.campushub.repository.AgendaRepository;
import com.campushub.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AgendaService {
    private final EventRepository events;
    private final AgendaRepository agenda;
    private final AgendaAssembler assembler;

    public AgendaService(EventRepository events, AgendaRepository agenda, AgendaAssembler assembler) {
        this.events = events;
        this.agenda = agenda;
        this.assembler = assembler;
    }

    public AgendaItem tree(long eventId) {
        Event event = events.findById(eventId).orElseThrow(() -> CampusException.missing("Event", eventId));
        return view(assemble(event), true);
    }

    public List<OutlineRow> outline(long eventId) {
        if (!events.existsById(eventId)) throw CampusException.missing("Event", eventId);
        return agenda.findByEventIdOrderByIdAsc(eventId).stream().map(OutlineRow::of).toList();
    }

    @Transactional
    public AgendaItem append(long eventId, NewAgendaItem body) {
        Event event = events.lockById(eventId).orElseThrow(() -> CampusException.missing("Event", eventId));
        List<AgendaEntry> rows = agenda.findByEventIdOrderByIdAsc(eventId);
        if (rows.size() >= 250) throw CampusException.invalid("title", "An agenda can contain up to 250 items.");
        checkParent(body.parentId(), rows);
        agenda.save(new AgendaEntry(eventId, body.parentId(), body.title().strip(),
                body.description() == null ? "" : body.description().strip(), body.minutes()));
        // Assemble within the transaction so an invalid tree or an incomplete implementation rolls back the append.
        return view(assemble(event), true);
    }

    public Map<String, Object> demo() {
        Event event = events.findAllByOrderByIdAsc().get(1);
        AgendaNode root = assemble(event);
        return Map.of("event", event.getTitle(), "activities", root.activityCount(),
                "minutes", root.durationMinutes(), "description", root.describe());
    }

    private AgendaNode assemble(Event event) {
        return assembler.assemble(event.getTitle(), agenda.findByEventIdOrderByIdAsc(event.getId()));
    }

    private static void checkParent(Long parent, List<AgendaEntry> rows) {
        var byId = rows.stream().collect(Collectors.toMap(AgendaEntry::getId, Function.identity()));
        int depth = 1;
        while (parent != null) {
            if (++depth > 6) throw CampusException.invalid("parentId", "Agenda depth is limited to six levels.");
            AgendaEntry entry = byId.get(parent);
            if (entry == null || entry.getMinutes() != null) {
                throw CampusException.invalid("parentId", "The parent must be a group in this event’s agenda.");
            }
            parent = entry.getParentId();
        }
    }

    private static AgendaItem view(AgendaNode node, boolean root) {
        return new AgendaItem(node.id(), node.title(), root ? node.describe() : node.description(),
                node.group(), node.durationMinutes(), node.activityCount(),
                node.children().stream().map(child -> view(child, false)).toList());
    }
}
