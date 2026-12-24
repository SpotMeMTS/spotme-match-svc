package com.spotme.match.api;

import com.spotme.match.service.SpotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/spots")
public class SpotController {
    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpotResponse create(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody CreateSpotRequest request) {
        return SpotResponse.from(spotService.create(principalId(jwt), request));
    }

    @GetMapping("/{spotId}")
    public SpotResponse get(@PathVariable UUID spotId) {
        return SpotResponse.from(spotService.get(spotId));
    }

    @PostMapping("/{spotId}/cancel")
    public SpotResponse cancel(@PathVariable UUID spotId,
                               @AuthenticationPrincipal Jwt jwt) {
        return SpotResponse.from(spotService.cancel(spotId, principalId(jwt)));
    }

    @PostMapping("/{spotId}/participants")
    @ResponseStatus(HttpStatus.CREATED)
    public void join(@PathVariable UUID spotId,
                     @AuthenticationPrincipal Jwt jwt) {
        spotService.confirmParticipant(spotId, principalId(jwt));
    }

    @DeleteMapping("/{spotId}/participants/{participantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable UUID spotId,
                      @PathVariable UUID participantId,
                      @AuthenticationPrincipal Jwt jwt) {
        spotService.cancelParticipant(spotId, participantId, principalId(jwt));
    }

    private UUID principalId(Jwt jwt) {
        Object value = jwt.getClaims().getOrDefault("uuid", jwt.getSubject());
        return UUID.fromString(value.toString());
    }
}
