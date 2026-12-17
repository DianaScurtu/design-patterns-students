package com.campushub.controller;

import com.campushub.domain.Channel;
import com.campushub.dto.NotificationContracts.ChangeResult;
import com.campushub.dto.NotificationContracts.NotificationView;
import com.campushub.dto.NotificationContracts.ReviseEvent;
import com.campushub.dto.NotificationContracts.Subscribe;
import com.campushub.dto.NotificationContracts.SubscriptionView;
import com.campushub.service.EventChanges;
import com.campushub.service.EventSubscriptions;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
class NotificationController {
    private final EventSubscriptions subscriptions;
    private final EventChanges changes;

    NotificationController(EventSubscriptions subscriptions, EventChanges changes) {
        this.subscriptions = subscriptions;
        this.changes = changes;
    }

    @GetMapping("/api/notifications")
    List<NotificationView> center(@RequestParam(required = false) Long eventId) { return subscriptions.center(eventId); }

    @GetMapping("/api/events/{id}/subscriptions")
    List<SubscriptionView> list(@PathVariable long id) { return subscriptions.list(id); }

    @PostMapping("/api/events/{id}/subscriptions")
    SubscriptionView subscribe(@PathVariable long id, @Valid @RequestBody Subscribe body) {
        return subscriptions.subscribe(id, body);
    }

    @DeleteMapping("/api/events/{id}/subscriptions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unsubscribe(@PathVariable long id, @RequestParam long participantId, @RequestParam Channel channel) {
        subscriptions.unsubscribe(id, participantId, channel);
    }

    @PatchMapping("/api/events/{id}")
    ChangeResult revise(@PathVariable long id, @Valid @RequestBody ReviseEvent request) { return changes.revise(id, request); }

    @PostMapping("/api/events/{id}/cancel")
    ChangeResult cancel(@PathVariable long id) { return changes.cancel(id); }
}
