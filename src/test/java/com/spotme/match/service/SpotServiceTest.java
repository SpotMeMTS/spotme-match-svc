package com.spotme.match.service;

import com.spotme.match.api.CreateSpotRequest;
import com.spotme.match.domain.Spot;
import com.spotme.match.domain.SpotAudience;
import com.spotme.match.domain.SpotStatus;
import com.spotme.match.repository.SpotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SpotServiceTest {
    @Autowired
    private SpotService spotService;

    @Autowired
    private SpotRepository spotRepository;

    @Autowired
    private FeedService feedService;

    @Test
    void reachesCapacityAndTransitionsToFull() {
        Instant startsAt = Instant.now().plus(1, ChronoUnit.DAYS);
        Spot spot = spotService.create(
                UUID.randomUUID(),
                new CreateSpotRequest(
                        "Strength session", "Test", SpotAudience.FRIENDS,
                        UUID.randomUUID(), List.of(UUID.randomUUID()),
                        startsAt, startsAt.plus(1, ChronoUnit.HOURS),
                        "America/Chicago", 2
                )
        );

        spotService.confirmParticipant(spot.getId(), UUID.randomUUID());
        spotService.confirmParticipant(spot.getId(), UUID.randomUUID());

        assertThat(spotRepository.findById(spot.getId()).orElseThrow().getStatus())
                .isEqualTo(SpotStatus.FULL);
    }

    @Test
    void hidesFullSpotsByDefaultInFeed() {
        Instant startsAt = Instant.now().plus(2, ChronoUnit.DAYS);
        Spot spot = spotService.create(
                UUID.randomUUID(),
                new CreateSpotRequest(
                        "Full session", "Test", SpotAudience.COMMUNITY,
                        UUID.randomUUID(), List.of(UUID.randomUUID()),
                        startsAt, startsAt.plus(1, ChronoUnit.HOURS),
                        "America/Chicago", 2
                )
        );
        spotService.confirmParticipant(spot.getId(), UUID.randomUUID());
        spotService.confirmParticipant(spot.getId(), UUID.randomUUID());

        var feed = feedService.get(null, 20, true);

        assertThat(feed.items())
                .noneMatch(item -> item.id().equals(spot.getId()));
    }
}
