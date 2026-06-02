package com.example.task.library.service;

import com.example.task.library.model.Author;
import com.example.task.library.model.Book;
import com.example.task.library.repository.AuthorRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LibrarySeedData {

    private final AuthorRepository authorRepository;

    public LibrarySeedData(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional
    public void ensureSeeded() {
        if (authorRepository.count() > 0) {
            return;
        }

        Author robertMartin = new Author();
        robertMartin.setName("Robert Martin");
        robertMartin.addBook(book("Clean Code"));
        robertMartin.addBook(book("Clean Architecture"));

        Author martinFowler = new Author();
        martinFowler.setName("Martin Fowler");
        martinFowler.addBook(book("Refactoring"));
        martinFowler.addBook(book("Patterns of Enterprise Application Architecture"));

        authorRepository.save(robertMartin);
        authorRepository.save(martinFowler);
    }

    private Book book(String title) {
        Book book = new Book();
        book.setTitle(title);
        return book;
    }
}
