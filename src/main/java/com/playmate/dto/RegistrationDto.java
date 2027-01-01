package com.playmate.dto;

import com.playmate.model.RegistrationStatus;

import java.time.Instant;

public record RegistrationDto(
        long id,
        long eventId,
        String eventTitle,
        RegistrationStatus status,
        Instant registeredAt
) {
}
