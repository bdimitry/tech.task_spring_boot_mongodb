package com.example.task.nplusone.dto;

import java.util.List;

public record NPlusOneAuthorsResponse(
        List<NPlusOneAuthorResponse> authors,
        long queryCount
) {}
