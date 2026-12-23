package com.playmate.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PatchEventRequest(

        @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank.")
        @Size(max = 100, message = "Title must not exceed 100 characters.")
        String title,

        @Pattern(regexp = "(?s).*\\S.*", message = "Category must not be blank.")
        String category,

        @Pattern(regexp = "(?s).*\\S.*", message = "Location must not be blank.")
        @Size(max = 100, message = "Location must not exceed 100 characters.")
        String location,

        @Positive(message = "Capacity must be greater than 0.")
        Integer capacity
) {}