package com.example.task.notes.dto;

import java.util.Map;

public record NoteStatsResponse(
        Map<String, Integer> stats
) {}
