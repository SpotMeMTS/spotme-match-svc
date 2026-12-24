package com.spotme.match.api;

import com.spotme.match.domain.Spot;
import com.spotme.match.domain.SpotAudience;
import com.spotme.match.domain.SpotStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record SpotResponse(
        UUID id,
        String title,
        String description,
        SpotStatus status,
        SpotAudience audience,
        UUID authorId,
        UUID venueId,
        Set<UUID> activityIds,
        Instant startsAt,
        Instant endsAt,
        String timeZone,
        int capacity,
        int confirmedCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static SpotResponse from(Spot spot) {
        return new SpotResponse(
                spot.getId(), spot.getTitle(), spot.getDescription(), spot.getStatus(),
                spot.getAudience(), spot.getAuthorId(), spot.getVenueId(), spot.getActivityIds(),
                spot.getSchedule().startsAt(), spot.getSchedule().endsAt(),
                spot.getSchedule().timeZone(), spot.getCapacity(), spot.getConfirmedCount(),
                spot.getCreatedAt(), spot.getUpdatedAt()
        );
    }
}
