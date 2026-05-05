package com.example.task.notes.dto;

import java.util.List;

public record NoteBatchResponse(
        List<NoteResponse> items,
        int createdCount
) {}
