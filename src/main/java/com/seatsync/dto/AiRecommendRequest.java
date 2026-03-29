package com.seatsync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiRecommendRequest {

    @NotBlank
    private String query;
}
