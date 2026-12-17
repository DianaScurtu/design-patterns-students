package com.campushub.controller;

import com.campushub.domain.AddOn;
import com.campushub.domain.Channel;
import com.campushub.patterns.structural.adapter.NotificationChannels;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.service.AgendaService;
import com.campushub.service.BookingPricingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/explorer")
class StructuralExplorerController {
    private final NotificationChannels notifications;
    private final ReservationFacade facade;
    private final AgendaService agendas;
    private final BookingPricingService pricing;

    StructuralExplorerController(NotificationChannels notifications, ReservationFacade facade,
                                 AgendaService agendas, BookingPricingService pricing) {
        this.notifications = notifications;
        this.facade = facade;
        this.agendas = agendas;
        this.pricing = pricing;
    }

    @GetMapping("/A2-AD")
    Object adapters() {
        var notice = new Notice("student@example.test", "+15550100099", "Demo", "CampusHub trace");
        return Map.of("email", notifications.send(Channel.EMAIL, notice), "sms", notifications.send(Channel.SMS, notice));
    }

    @GetMapping("/A2-DE")
    Object decorators() {
        var amount = new BigDecimal("40.00");
        return pricing.decorate("STANDARD", amount, amount, Set.of(AddOn.CERTIFICATE, AddOn.MATERIALS));
    }

    @GetMapping("/A2-FA")
    Object facade() { return facade.preview(); }

    @GetMapping("/A2-CO")
    Object composite() { return agendas.demo(); }
}
