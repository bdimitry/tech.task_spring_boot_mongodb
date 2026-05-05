package com.example.task.nplusone.service;

import com.example.task.nplusone.dto.NPlusOneAuthorResponse;
import com.example.task.nplusone.dto.NPlusOneAuthorsResponse;
import com.example.task.nplusone.dto.NPlusOneBookResponse;
import com.example.task.nplusone.model.Author;
import com.example.task.nplusone.repository.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NPlusOneDemoService {

    private final AuthorRepository authorRepository;
    private final NPlusOneDemoData demoData;
    private final EntityManager entityManager;
    private final EntityManagerFactory entityManagerFactory;

    public NPlusOneDemoService(
            AuthorRepository authorRepository,
            NPlusOneDemoData demoData,
            EntityManager entityManager,
            EntityManagerFactory entityManagerFactory
    ) {
        this.authorRepository = authorRepository;
        this.demoData = demoData;
        this.entityManager = entityManager;
        this.entityManagerFactory = entityManagerFactory;
    }

    @Transactional
    public NPlusOneAuthorsResponse getAuthorsWithUnsolvedNPlusOne() {
        demoData.ensureSeeded();
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        List<NPlusOneAuthorResponse> authors = authorRepository.findAll().stream()
                .map(this::toResponseWithLazyBooks)
                .toList();

        return new NPlusOneAuthorsResponse(authors, statistics.getPrepareStatementCount());
    }

    private NPlusOneAuthorResponse toResponseWithLazyBooks(Author author) {
        List<NPlusOneBookResponse> books = author.getBooks().stream()
                .map(book -> new NPlusOneBookResponse(book.getId(), book.getTitle()))
                .toList();

        return new NPlusOneAuthorResponse(author.getId(), author.getName(), books);
    }
}
