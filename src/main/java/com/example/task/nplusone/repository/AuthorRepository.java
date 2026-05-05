package com.example.task.nplusone.repository;

import com.example.task.nplusone.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
