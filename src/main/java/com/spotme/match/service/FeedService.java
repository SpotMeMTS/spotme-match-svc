package com.spotme.match.service;

import com.spotme.match.api.SpotResponse;
import com.spotme.match.domain.Spot;
import com.spotme.match.repository.SpotRepository;
import com.spotme.spring.api.CursorPage;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class FeedService {
    private final SpotRepository repository;

    public FeedService(SpotRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CursorPage<SpotResponse> get(String cursor, int limit, boolean hideClosed) {
        CursorPosition position = decode(cursor);
        List<Spot> spots = repository.findFeed(
                hideClosed, position.startsAt(), position.id(), PageRequest.of(0, limit + 1)
        );
        boolean hasMore = spots.size() > limit;
        List<Spot> page = hasMore ? spots.subList(0, limit) : spots;
        String nextCursor = hasMore ? encode(page.getLast()) : null;
        return new CursorPage<>(page.stream().map(SpotResponse::from).toList(), nextCursor, hasMore);
    }

    private String encode(Spot spot) {
        String raw = spot.getSchedule().startsAt() + "|" + spot.getId();
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private CursorPosition decode(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return new CursorPosition(null, null);
        }
        try {
            String raw = new String(
                    Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8
            );
            String[] fields = raw.split("\\|", -1);
            if (fields.length != 2) {
                throw new IllegalArgumentException("Invalid cursor");
            }
            return new CursorPosition(Instant.parse(fields[0]), UUID.fromString(fields[1]));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid feed cursor", exception);
        }
    }

    private record CursorPosition(Instant startsAt, UUID id) {
    }
}
