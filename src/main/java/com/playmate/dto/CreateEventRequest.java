package com.playmate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateEventRequest(
        @NotBlank(message = "Event title is required.")
        @Size(max = 100, message = "Title must not exceed 100 characters.")
        String title,

        @NotBlank(message = "Event category is required.")
        String category,

        @NotBlank(message = "Event location is required.")
        @Size(max = 100, message = "Location must not exceed 100 characters.")
        String location,

        @NotNull(message = "Capacity is required.")
        @Positive(message = "Capacity must be greater than 0.")
        Integer capacity
){}
