package com.example.task.nplusone.repository;

import com.example.task.nplusone.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
