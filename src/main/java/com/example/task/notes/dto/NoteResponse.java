package com.example.task.notes.dto;

import com.example.task.notes.model.Tag;

import java.time.Instant;
import java.util.Set;

public record NoteResponse(
        String id,
        String title,
        String userId,
        Instant createdDate,
        String text,
        Set<Tag> tags
) {}
