package com.campushub.dto;

import com.campushub.domain.AddOn;
import com.campushub.domain.Booking;
import com.campushub.domain.Channel;
import com.campushub.domain.Participant;
import com.campushub.domain.ParticipantCategory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class BookingContracts {
    private BookingContracts() {}

    public record BookingRequest(@NotNull @Positive Long eventId, @NotNull @Positive Long participantId,
                                 Set<@NotNull AddOn> addons, Channel channel) {
        public BookingRequest {
            if (addons == null) addons = Set.of();
            if (channel == null) channel = Channel.EMAIL;
        }
    }

    public record RegisterParticipant(@NotBlank @Size(max = 100) String name,
                                      @NotBlank @Email @Size(max = 254) String email,
                                      @NotBlank @Pattern(regexp = "\\+[1-9][0-9]{7,14}") String phone,
                                      @NotNull ParticipantCategory category) {}

    public record ParticipantView(long id, String name, ParticipantCategory category, boolean eligible) {
        public static ParticipantView of(Participant participant) {
            return new ParticipantView(participant.getId(), participant.getName(),
                    participant.getCategory(), participant.isEligible());
        }
    }

    public record PriceLine(String description, BigDecimal amount) {}

    public record PriceBreakdown(String policy, BigDecimal basePrice, BigDecimal discount, BigDecimal discountedBase,
                                 List<PriceLine> addons, BigDecimal total) {}

    public record BookingView(long id, long eventId, String eventTitle, long participantId, String participant,
                              List<AddOn> addons, BigDecimal total, Channel channel, String confirmationReference,
                              Instant bookedAt) {
        public static BookingView of(Booking booking) {
            return new BookingView(booking.getId(), booking.getEvent().getId(), booking.getEvent().getTitle(),
                    booking.getParticipant().getId(), booking.getParticipant().getName(),
                    booking.getAddons().stream().sorted().toList(), booking.getTotal(),
                    booking.getChannel(), booking.getConfirmationReference(), booking.getBookedAt());
        }
    }
}
