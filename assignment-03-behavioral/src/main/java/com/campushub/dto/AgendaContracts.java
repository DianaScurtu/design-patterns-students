package com.campushub.dto;

import com.campushub.domain.AgendaEntry;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class AgendaContracts {
    private AgendaContracts() {}

    /** A null duration intentionally means a group, including an empty one. */
    public record NewAgendaItem(@Positive Long parentId, @NotBlank @Size(max = 100) String title,
                                @Size(max = 400) String description, @Min(1) @Max(1440) Integer minutes) {}

    public record AgendaItem(long id, String title, String description, boolean group, int durationMinutes,
                             int activityCount, List<AgendaItem> children) {}

    public record OutlineRow(long id, Long parentId, String title, String description, Integer minutes) {
        public static OutlineRow of(AgendaEntry entry) {
            return new OutlineRow(entry.getId(), entry.getParentId(), entry.getTitle(),
                    entry.getDescription(), entry.getMinutes());
        }
    }
}
