package com.example.task.notes.controller;

import com.example.task.notes.dto.NoteBatchRequest;
import com.example.task.notes.dto.NoteBatchResponse;
import com.example.task.notes.dto.NoteRequest;
import com.example.task.notes.dto.NoteResponse;
import com.example.task.notes.dto.NoteStatsResponse;
import com.example.task.notes.dto.NotesPageResponse;
import com.example.task.notes.model.Tag;
import com.example.task.notes.service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * REST controller for notes.
 * <p>
 * Notes are scoped to a user and are addressed as:
 * /v1/users/{userId}/notes.
 */
@RestController
@RequestMapping("/v1/users/{userId}/notes")
@Validated
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<NoteResponse> create(
            @PathVariable("userId") String userId,
            @Valid @RequestBody NoteRequest req
    ) {
        NoteResponse created = service.create(userId, req);
        URI location = UriComponentsBuilder
                .fromPath("/v1/users/{userId}/notes/{id}")
                .buildAndExpand(userId, created.id())
                .encode()
                .toUri();

        return ResponseEntity
                .created(location)
                .body(created);
    }

    @PostMapping("/batch")
    public ResponseEntity<NoteBatchResponse> createBatch(
            @PathVariable("userId") String userId,
            @Valid @RequestBody NoteBatchRequest req
    ) {
        return ResponseEntity.status(201).body(service.createBatch(userId, req));
    }

    @GetMapping
    public ResponseEntity<NotesPageResponse> list(
            @PathVariable("userId") String userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Tag tag
    ) {
        return ResponseEntity.ok(service.list(userId, page, size, tag));
    }

    @GetMapping("/{id}/text")
    public ResponseEntity<NoteResponse> text(
            @PathVariable("userId") String userId,
            @PathVariable("id") String id
    ) {
        return ResponseEntity.ok(service.getText(userId, id));
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<NoteStatsResponse> stats(
            @PathVariable("userId") String userId,
            @PathVariable("id") String id
    ) {
        return ResponseEntity.ok(service.getStats(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> update(
            @PathVariable("userId") String userId,
            @PathVariable("id") String id,
            @Valid @RequestBody NoteRequest req
    ) {
        return ResponseEntity.ok(service.update(userId, id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("userId") String userId,
            @PathVariable("id") String id
    ) {
        service.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
