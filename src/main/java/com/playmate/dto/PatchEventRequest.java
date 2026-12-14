package com.playmate.dto;

public record PatchEventRequest(
        String title,
        String category,
        String location,
        Integer capacity) {}
