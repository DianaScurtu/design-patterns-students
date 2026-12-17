package com.campushub.dto;

import com.campushub.domain.Event;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventStatus;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EventContracts {
    private EventContracts() {}

    public record CreateEvent(
            @NotNull EventType type, @NotNull EventFormat format,
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 100) String organizer,
            @NotNull LocalDateTime startsAt, @NotNull @Min(1) @Max(10000) Integer capacity,
            @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal basePrice,
            @Size(max = 150) String location, @Size(max = 1000) String description,
            @Size(max = 8) List<@NotBlank @Size(max = 32) String> tags) {}

    public record DuplicateEdition(@Size(max = 120) String title) {}

    public record EventView(Long id, EventType type, EventFormat format, EventStatus status, String title,
                            String organizer, LocalDateTime startsAt, int capacity, BigDecimal basePrice,
                            String location, String description, String track, List<String> tags,
                            ResourceFamily resources) {
        public static EventView of(Event event) {
            return new EventView(event.getId(), event.getType(), event.getFormat(), event.getStatus(),
                    event.getTitle(), event.getOrganizer(), event.getStartsAt(), event.getCapacity(),
                    event.getBasePrice(), event.getLocation(), event.getDescription(), event.getTrack(),
                    event.getTags(), event.resources());
        }
    }
}
