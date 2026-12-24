package com.spotme.match.api;

import com.spotme.match.service.FeedService;
import com.spotme.spring.api.CursorPage;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/feed")
public class FeedController {
    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping
    public CursorPage<SpotResponse> get(
            @RequestParam(required = false) String cursor,
            @Min(1) @Max(50) @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "true") boolean hideClosed) {
        return feedService.get(cursor, limit, hideClosed);
    }
}
