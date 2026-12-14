package com.playmate.dto;

public record UpdateEventRequest(
        String title,
        String category,
        String location,
        int capacity
){}