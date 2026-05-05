package com.example.task.notes.service;

import com.example.task.notes.dto.NoteBatchRequest;
import com.example.task.notes.dto.NoteBatchResponse;
import com.example.task.notes.dto.NoteRequest;
import com.example.task.notes.dto.NoteResponse;
import com.example.task.notes.dto.NoteStatsResponse;
import com.example.task.notes.dto.NotesPageResponse;
import com.example.task.notes.model.Tag;

/**
 * Notes business API.
 * <p>
 * The userId comes from the URL path and must be used to scope every operation
 * to the note owner.
 */
public interface NoteService {

    NoteResponse create(String userId, NoteRequest req);

    NoteBatchResponse createBatch(String userId, NoteBatchRequest req);

    NoteResponse update(String userId, String id, NoteRequest req);

    void delete(String userId, String id);

    NotesPageResponse list(String userId, int page, int size, Tag tag);

    NoteResponse getText(String userId, String id);

    NoteStatsResponse getStats(String userId, String id);
}
