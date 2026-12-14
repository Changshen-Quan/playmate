package com.playmate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PatchEventRequest(
        @NotBlank
        @Size(max=100)
        String title,

        @NotBlank
        String category,

        @NotBlank
        @Size(max=100)
        String location,

        @Positive
        Integer capacity) {}
