package com.example.task.notes.service;

import com.example.task.notes.dto.NoteBatchRequest;
import com.example.task.notes.dto.NoteBatchResponse;
import com.example.task.notes.dto.NoteRequest;
import com.example.task.notes.dto.NoteResponse;
import com.example.task.notes.dto.NoteStatsResponse;
import com.example.task.notes.dto.NotesPageResponse;
import com.example.task.notes.exception.NotFoundException;
import com.example.task.notes.model.Note;
import com.example.task.notes.model.Tag;
import com.example.task.notes.repository.NoteRepository;
import com.example.task.notes.util.WordStatsCalculator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Default implementation of {@link NoteService}.
 * <p>
 * Always query notes by (id + userId) to avoid exposing another user's data.
 */
@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository repo;
    private final WordStatsCalculator statsCalculator;

    public NoteServiceImpl(NoteRepository repo, WordStatsCalculator statsCalculator) {
        this.repo = repo;
        this.statsCalculator = statsCalculator;
    }

    @Override
    public NoteResponse create(String userId, NoteRequest req) {
        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(req.title());
        note.setText(req.text());
        note.setTags(req.tags() == null ? Set.of() : req.tags());
        note.setCreatedDate(Instant.now());

        Note saved = repo.save(note);
        return toFullResponse(saved);
    }

    @Override
    public NoteBatchResponse createBatch(String userId, NoteBatchRequest req) {
        Instant now = Instant.now();

        List<Note> notes = req.notes().stream()
                .map(item -> {
                    Note note = new Note();
                    note.setUserId(userId);
                    note.setTitle(item.title());
                    note.setText(item.text());
                    note.setTags(item.tags() == null ? Set.of() : item.tags());
                    note.setCreatedDate(now);
                    return note;
                })
                .toList();

        List<NoteResponse> items = repo.saveAll(notes).stream()
                .map(this::toFullResponse)
                .toList();

        return new NoteBatchResponse(items, items.size());
    }

    @Override
    public NoteResponse update(String userId, String id, NoteRequest req) {
        Note note = repo.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));

        note.setTitle(req.title());
        note.setText(req.text());
        note.setTags(req.tags() == null ? Set.of() : req.tags());

        Note saved = repo.save(note);
        return toFullResponse(saved);
    }

    @Override
    public void delete(String userId, String id) {
        if (!repo.existsByIdAndUserId(id, userId)) {
            throw new NotFoundException("Note not found");
        }
        repo.deleteByIdAndUserId(id, userId);
    }

    @Override
    public NotesPageResponse list(String userId, int page, int size, Tag tag) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));

        var p = (tag == null)
                ? repo.findAllByUserId(userId, pageable)
                : repo.findAllByUserIdAndTagsContaining(userId, tag, pageable);

        var items = p.getContent().stream()
                .map(this::toListItemResponse)
                .toList();

        return new NotesPageResponse(items, page, size, p.getTotalElements(), p.getTotalPages());
    }

    @Override
    public NoteResponse getText(String userId, String id) {
        Note note = repo.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));

        return new NoteResponse(
                note.getId(),
                null,
                note.getUserId(),
                null,
                note.getText(),
                null
        );
    }

    @Override
    public NoteStatsResponse getStats(String userId, String id) {
        Note note = repo.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));

        Map<String, Integer> stats = statsCalculator.countWords(note.getText());
        return new NoteStatsResponse(stats);
    }

    private NoteResponse toFullResponse(Note n) {
        return new NoteResponse(
                n.getId(),
                n.getTitle(),
                n.getUserId(),
                n.getCreatedDate(),
                n.getText(),
                n.getTags()
        );
    }

    private NoteResponse toListItemResponse(Note n) {
        return new NoteResponse(
                n.getId(),
                n.getTitle(),
                n.getUserId(),
                n.getCreatedDate(),
                null,
                n.getTags()
        );
    }
}
