package com.example.task.nplusone.service;

import com.example.task.nplusone.model.Author;
import com.example.task.nplusone.model.Book;
import com.example.task.nplusone.repository.AuthorRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class NPlusOneDemoData {

    private final AuthorRepository authorRepository;

    public NPlusOneDemoData(AuthorRepository authorRepository) {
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
