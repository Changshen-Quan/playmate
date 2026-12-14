package com.playmate.dto;

public record CreateEventRequest(
        String title,
        String category,
        String location,
        int capacity
){}
