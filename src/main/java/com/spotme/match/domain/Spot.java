package com.spotme.match.domain;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "spots", indexes = {
        @Index(name = "idx_spot_status_start", columnList = "status, starts_at, id"),
        @Index(name = "idx_spot_venue_start", columnList = "venue_id, starts_at"),
        @Index(name = "idx_spot_author_start", columnList = "author_id, starts_at")
})
public class Spot {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpotStatus status = SpotStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpotAudience audience;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @ElementCollection
    @CollectionTable(name = "spot_activities", joinColumns = @JoinColumn(name = "spot_id"))
    @Column(name = "activity_id", nullable = false)
    private Set<UUID> activityIds = new LinkedHashSet<>();

    @Embedded
    private SpotSchedule schedule;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "confirmed_count", nullable = false)
    private int confirmedCount;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Spot() {
    }

    public Spot(String title, String description, SpotAudience audience, UUID authorId,
                UUID venueId, Collection<UUID> activityIds, SpotSchedule schedule, int capacity) {
        if (capacity < 2 || capacity > 20) {
            throw new IllegalArgumentException("capacity must be between 2 and 20");
        }
        if (activityIds == null || activityIds.isEmpty()) {
            throw new IllegalArgumentException("at least one activityId is required");
        }
        this.title = title;
        this.description = description;
        this.audience = audience;
        this.authorId = authorId;
        this.venueId = venueId;
        this.activityIds.addAll(activityIds);
        this.schedule = schedule;
        this.capacity = capacity;
    }

    public void cancel(UUID requestingUserId) {
        if (!authorId.equals(requestingUserId)) {
            throw new SecurityException("Only the author may cancel the Spot");
        }
        if (isTerminal()) {
            throw new IllegalStateException("Terminal Spots cannot be cancelled");
        }
        status = SpotStatus.CANCELLED;
        updatedAt = Instant.now();
    }

    public boolean isTerminal() {
        return status == SpotStatus.CANCELLED || status == SpotStatus.EXPIRED
                || status == SpotStatus.COMPLETED;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public SpotAudience getAudience() {
        return audience;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public UUID getVenueId() {
        return venueId;
    }

    public Set<UUID> getActivityIds() {
        return Set.copyOf(activityIds);
    }

    public SpotSchedule getSchedule() {
        return schedule;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getConfirmedCount() {
        return confirmedCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
