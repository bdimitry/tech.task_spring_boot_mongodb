package com.example.task.library.controller;

import com.example.task.library.dto.AuthorResponse;
import com.example.task.library.dto.AuthorsResponse;
import com.example.task.library.dto.BookResponse;
import com.example.task.library.dto.CreateAuthorRequest;
import com.example.task.library.dto.CreateBookRequest;
import com.example.task.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/library")
public class LibraryController {

    private final LibraryService service;

    public LibraryController(LibraryService service) {
        this.service = service;
    }

    @GetMapping("/authors/naive")
    public AuthorsResponse authorsNaive() {
        return service.getAuthorsNaive();
    }

    @GetMapping("/authors")
    public AuthorsResponse authors() {
        return service.getAuthorsFixed();
    }

    @GetMapping("/authors/{id}")
    public AuthorResponse authorById(@PathVariable Long id) {
        return service.getAuthorById(id);
    }

    @PostMapping("/authors")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse createAuthor(@Valid @org.springframework.web.bind.annotation.RequestBody CreateAuthorRequest req) {
        return service.createAuthor(req);
    }

    @PostMapping("/authors/{id}/books")
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addBook(
            @PathVariable Long id,
            @Valid @org.springframework.web.bind.annotation.RequestBody CreateBookRequest req
    ) {
        return service.addBook(id, req);
    }
}
