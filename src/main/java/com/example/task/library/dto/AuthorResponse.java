package com.example.task.library.dto;

import java.util.List;

public record AuthorResponse(
        Long id,
        String name,
        List<BookResponse> books
) {}
