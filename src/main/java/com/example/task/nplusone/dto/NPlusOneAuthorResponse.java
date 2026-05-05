package com.example.task.nplusone.dto;

import java.util.List;

public record NPlusOneAuthorResponse(
        Long id,
        String name,
        List<NPlusOneBookResponse> books
) {}
