package com.playmate.dto;

public record EventRequest(
        String title,
        String category,
        String location,
        int capacity
){}
