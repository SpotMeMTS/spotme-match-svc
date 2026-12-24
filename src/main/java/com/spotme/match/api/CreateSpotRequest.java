package com.spotme.match.api;

import com.spotme.match.domain.SpotAudience;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public record CreateSpotRequest(
        @NotBlank @Size(min = 3, max = 120) String title,
        @Size(max = 2000) String description,
        @NotNull SpotAudience audience,
        @NotNull UUID venueId,
        @NotEmpty List<UUID> activityIds,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        @NotBlank String timeZone,
        @Min(2) @Max(20) int capacity
) {
}
