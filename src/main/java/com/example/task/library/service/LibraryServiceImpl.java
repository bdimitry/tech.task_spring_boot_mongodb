package com.example.task.library.service;

import com.example.task.library.dto.AuthorResponse;
import com.example.task.library.dto.AuthorsResponse;
import com.example.task.library.dto.BookResponse;
import com.example.task.library.dto.CreateAuthorRequest;
import com.example.task.library.dto.CreateBookRequest;
import com.example.task.library.exception.LibraryNotFoundException;
import com.example.task.library.model.Author;
import com.example.task.library.model.Book;
import com.example.task.library.repository.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class  LibraryServiceImpl implements LibraryService {

    private final AuthorRepository authorRepository;
    private final LibrarySeedData seedData;
    private final EntityManager entityManager;
    private final EntityManagerFactory entityManagerFactory;

    public LibraryServiceImpl(
            AuthorRepository authorRepository,
            LibrarySeedData seedData,
            EntityManager entityManager,
            EntityManagerFactory entityManagerFactory
    ) {
        this.authorRepository = authorRepository;
        this.seedData = seedData;
        this.entityManager = entityManager;
        this.entityManagerFactory = entityManagerFactory;
    }

    @Override
    @Transactional
    public AuthorsResponse getAuthorsNaive() {
        seedData.ensureSeeded();
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        long before = statistics.getPrepareStatementCount();

        List<AuthorResponse> authors = authorRepository.findAll().stream()
                .map(this::toResponseWithLazyBooks)
                .toList();

        return new AuthorsResponse(authors, statistics.getPrepareStatementCount() - before);
    }

    @Override
    @Transactional
    public AuthorsResponse getAuthorsFixed() {
        seedData.ensureSeeded();
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        long before = statistics.getPrepareStatementCount();

        List<AuthorResponse> authors = authorRepository.findAllWithBooks().stream()
                .map(this::toResponseWithBooks)
                .toList();

        return new AuthorsResponse(authors, statistics.getPrepareStatementCount() - before);
    }

    @Override
    @Transactional
    public AuthorResponse getAuthorById(Long id) {
        seedData.ensureSeeded();
        entityManager.flush();
        entityManager.clear();

        Author author = authorRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new LibraryNotFoundException("Author not found"));

        return toResponseWithBooks(author);
    }

    @Override
    @Transactional
    public AuthorResponse createAuthor(CreateAuthorRequest req) {
        seedData.ensureSeeded();

        Author author = new Author();
        author.setName(req.name());

        Author saved = authorRepository.save(author);
        return toResponseWithBooks(saved);
    }

    @Override
    @Transactional
    public BookResponse addBook(Long authorId, CreateBookRequest req) {
        seedData.ensureSeeded();

        Author author = authorRepository.findByIdWithBooks(authorId)
                .orElseThrow(() -> new LibraryNotFoundException("Author not found"));

        Book book = new Book();
        book.setTitle(req.title());
        author.addBook(book);

        Author saved = authorRepository.save(author);
        Book savedBook = saved.getBooks().get(saved.getBooks().size() - 1);
        return new BookResponse(savedBook.getId(), savedBook.getTitle());
    }

    private AuthorResponse toResponseWithLazyBooks(Author author) {
        List<BookResponse> books = author.getBooks().stream()
                .map(book -> new BookResponse(book.getId(), book.getTitle()))
                .toList();

        return new AuthorResponse(author.getId(), author.getName(), books);
    }

    private AuthorResponse toResponseWithBooks(Author author) {
        List<BookResponse> books = author.getBooks().stream()
                .map(book -> new BookResponse(book.getId(), book.getTitle()))
                .toList();

        return new AuthorResponse(author.getId(), author.getName(), books);
    }
}
