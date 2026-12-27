package com.playmate.dto;

public record EventDto(
        long id,
        String title,
        String category,
        String location,
        int capacity,
        long creatorId,
        String creatorName
) {}
