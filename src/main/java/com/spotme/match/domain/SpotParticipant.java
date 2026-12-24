package com.spotme.match.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "spot_participants", uniqueConstraints = {
        @UniqueConstraint(name = "uk_spot_participant", columnNames = {"spot_id", "user_id"})
})
public class SpotParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "spot_id", nullable = false)
    private UUID spotId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantStatus status = ParticipantStatus.CONFIRMED;

    @Column(name = "confirmed_at", nullable = false)
    private Instant confirmedAt = Instant.now();

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    protected SpotParticipant() {
    }

    public SpotParticipant(UUID spotId, UUID userId) {
        this.spotId = spotId;
        this.userId = userId;
    }

    public void cancel() {
        if (status == ParticipantStatus.CANCELLED) {
            throw new IllegalStateException("Participant is already cancelled");
        }
        status = ParticipantStatus.CANCELLED;
        cancelledAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getSpotId() {
        return spotId;
    }

    public UUID getUserId() {
        return userId;
    }

    public ParticipantStatus getStatus() {
        return status;
    }
}
