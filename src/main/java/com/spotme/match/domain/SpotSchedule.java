package com.spotme.match.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;

@Embeddable
public class SpotSchedule {
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(name = "time_zone", nullable = false)
    private String timeZone;

    protected SpotSchedule() {
    }

    public SpotSchedule(Instant startsAt, Instant endsAt, String timeZone) {
        if (endsAt.isBefore(startsAt) || endsAt.equals(startsAt)) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.timeZone = timeZone;
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    public String timeZone() {
        return timeZone;
    }
}
