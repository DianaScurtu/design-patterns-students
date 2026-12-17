package com.campushub.dto;

import com.campushub.domain.Channel;
import com.campushub.domain.Notification;
import com.campushub.domain.Subscription;
import com.campushub.dto.EventContracts.EventView;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDateTime;

public final class NotificationContracts {
    private NotificationContracts() {}

    public record Subscribe(@NotNull @Positive Long participantId, @NotNull Channel channel) {}

    public record SubscriptionView(long id, long participantId, String participant, Channel channel) {
        public static SubscriptionView of(Subscription subscription) {
            return new SubscriptionView(subscription.getId(), subscription.getParticipant().getId(),
                    subscription.getParticipant().getName(), subscription.getChannel());
        }
    }

    public record NotificationView(long id, long eventId, String recipient, Channel channel, String subject,
                                   String message, String reference, Instant sentAt) {
        public static NotificationView of(Notification notification) {
            return new NotificationView(notification.getId(), notification.getEventId(), notification.getRecipient(),
                    notification.getChannel(), notification.getSubject(), notification.getMessage(),
                    notification.getReference(), notification.getSentAt());
        }
    }

    public record ReviseEvent(@Size(max = 120) String title, @Size(max = 1000) String description,
                              @Size(max = 150) String location, LocalDateTime startsAt) {}

    public record ChangeResult(EventView event, int notificationsSent) {}
}
