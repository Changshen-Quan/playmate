package com.playmate.dto;

import com.playmate.model.UserRole;

import java.time.Instant;

public record UserDto(
        long id,
        String name,
        String email,
        UserRole role,
        Instant createdAt) {}
