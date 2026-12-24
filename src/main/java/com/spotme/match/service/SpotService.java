package com.spotme.match.service;

import com.spotme.match.api.CreateSpotRequest;
import com.spotme.match.domain.Spot;
import com.spotme.match.domain.SpotParticipant;
import com.spotme.match.domain.SpotSchedule;
import com.spotme.match.repository.SpotParticipantRepository;
import com.spotme.match.repository.SpotRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SpotService {
    private final SpotRepository spotRepository;
    private final SpotParticipantRepository participantRepository;

    public SpotService(SpotRepository spotRepository,
                       SpotParticipantRepository participantRepository) {
        this.spotRepository = spotRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public Spot create(UUID authorId, CreateSpotRequest request) {
        if (request.startsAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("startsAt must be in the future");
        }
        Spot spot = new Spot(
                request.title(), request.description(), request.audience(), authorId,
                request.venueId(), request.activityIds(),
                new SpotSchedule(request.startsAt(), request.endsAt(), request.timeZone()),
                request.capacity()
        );
        return spotRepository.save(spot);
    }

    @Transactional(readOnly = true)
    public Spot get(UUID spotId) {
        return spotRepository.findById(spotId)
                .orElseThrow(() -> new IllegalArgumentException("Spot not found"));
    }

    @Transactional
    public Spot cancel(UUID spotId, UUID authorId) {
        Spot spot = get(spotId);
        spot.cancel(authorId);
        return spotRepository.save(spot);
    }

    @Transactional
    public void confirmParticipant(UUID spotId, UUID userId) {
        Spot spot = get(spotId);
        if (spot.isTerminal()) {
            throw new IllegalStateException("Spot is not open");
        }
        try {
            participantRepository.saveAndFlush(new SpotParticipant(spotId, userId));
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("Participant is already confirmed", exception);
        }
        if (spotRepository.reserveSeat(spotId) != 1) {
            throw new IllegalStateException("Spot is full");
        }
        spotRepository.closeWhenFull(spotId);
    }

    @Transactional
    public void cancelParticipant(UUID spotId, UUID participantId, UUID requestingUserId) {
        SpotParticipant participant = participantRepository.findByIdAndSpotId(participantId, spotId)
                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));
        if (!participant.getUserId().equals(requestingUserId)) {
            throw new SecurityException("Only the participant may cancel participation");
        }
        participant.cancel();
        if (spotRepository.releaseSeat(spotId) != 1) {
            throw new IllegalStateException("Spot cannot release this seat");
        }
        participantRepository.save(participant);
    }
}
