package com.example.task.notes.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record NoteBatchRequest(
        @NotEmpty
        @Size(max = 100)
        List<@Valid NoteRequest> notes
) {}
