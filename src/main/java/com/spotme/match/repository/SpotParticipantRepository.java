package com.spotme.match.repository;

import com.spotme.match.domain.SpotParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpotParticipantRepository extends JpaRepository<SpotParticipant, UUID> {
    Optional<SpotParticipant> findByIdAndSpotId(UUID id, UUID spotId);
}
