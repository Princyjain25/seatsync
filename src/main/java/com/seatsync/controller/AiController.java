package com.seatsync.controller;

import com.seatsync.ai.EventRecommendationService;
import com.seatsync.dto.AiRecommendRequest;
import com.seatsync.dto.AiRecommendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final EventRecommendationService recommendationService;

    @PostMapping("/recommend")
    public ResponseEntity<AiRecommendResponse> recommend(@Valid @RequestBody AiRecommendRequest request) {
        return ResponseEntity.ok(recommendationService.recommend(request.getQuery()));
    }
}
