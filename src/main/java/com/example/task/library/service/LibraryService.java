package com.example.task.library.service;

import com.example.task.library.dto.AuthorResponse;
import com.example.task.library.dto.AuthorsResponse;
import com.example.task.library.dto.BookResponse;
import com.example.task.library.dto.CreateAuthorRequest;
import com.example.task.library.dto.CreateBookRequest;

public interface LibraryService {

    AuthorsResponse getAuthorsNaive();

    AuthorsResponse getAuthorsFixed();

    AuthorResponse getAuthorById(Long id);

    AuthorResponse createAuthor(CreateAuthorRequest req);

    BookResponse addBook(Long authorId, CreateBookRequest req);
}
