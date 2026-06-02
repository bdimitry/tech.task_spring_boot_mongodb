package com.example.task.library.dto;

import java.util.List;

public record AuthorsResponse(
        List<AuthorResponse> authors,
        long queryCount
) {}
