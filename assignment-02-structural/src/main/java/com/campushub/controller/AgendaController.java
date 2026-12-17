package com.campushub.controller;

import com.campushub.dto.AgendaContracts.AgendaItem;
import com.campushub.dto.AgendaContracts.NewAgendaItem;
import com.campushub.dto.AgendaContracts.OutlineRow;
import com.campushub.service.AgendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/events/{id}/agenda")
class AgendaController {
    private final AgendaService agendas;

    AgendaController(AgendaService agendas) { this.agendas = agendas; }

    @GetMapping
    AgendaItem tree(@PathVariable long id) { return agendas.tree(id); }

    @GetMapping("/outline")
    List<OutlineRow> outline(@PathVariable long id) { return agendas.outline(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AgendaItem append(@PathVariable long id, @Valid @RequestBody NewAgendaItem body) {
        return agendas.append(id, body);
    }
}
