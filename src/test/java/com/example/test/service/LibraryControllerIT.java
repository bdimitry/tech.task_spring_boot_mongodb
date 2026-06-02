package com.example.test.service;

import com.example.task.DemoApplication;
import com.example.task.library.dto.AuthorResponse;
import com.example.task.library.dto.AuthorsResponse;
import com.example.task.library.dto.BookResponse;
import com.example.task.library.repository.AuthorRepository;
import com.example.test.BaseMongoIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = DemoApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LibraryControllerIT extends BaseMongoIT {

    @Autowired TestRestTemplate rest;
    @Autowired AuthorRepository authorRepository;

    @BeforeEach
    void cleanRelationalData() {
        authorRepository.deleteAll();
    }

    @Test
    void authorsNaive_shouldExposeUnsolvedNPlusOneQueryCount() {
        ResponseEntity<AuthorsResponse> resp = rest.getForEntity(
                "/v1/library/authors/naive",
                AuthorsResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().queryCount()).isEqualTo(3);

        assertThat(resp.getBody().authors()).hasSize(2);
        assertThat(resp.getBody().authors()).extracting(author -> author.name())
                .containsExactly("Robert Martin", "Martin Fowler");
        assertThat(resp.getBody().authors()).extracting(author -> author.books().size())
                .containsExactly(2, 2);
    }

    @Test
    void authors_shouldReturnAllAuthors_usingFixedQueryCount() {
        ResponseEntity<AuthorsResponse> resp = rest.getForEntity(
                "/v1/library/authors",
                AuthorsResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().queryCount()).isEqualTo(1);
        assertThat(resp.getBody().authors()).hasSize(2);
        assertThat(resp.getBody().authors()).extracting(AuthorResponse::name)
                .containsExactly("Robert Martin", "Martin Fowler");
    }

    @Test
    void authorById_shouldReturnAuthorWithBooks() {
        ResponseEntity<AuthorsResponse> listResp = rest.getForEntity(
                "/v1/library/authors",
                AuthorsResponse.class
        );

        Long authorId = listResp.getBody().authors().get(0).id();

        ResponseEntity<AuthorResponse> resp = rest.getForEntity(
                "/v1/library/authors/" + authorId,
                AuthorResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().name()).isEqualTo("Robert Martin");
        assertThat(resp.getBody().books()).extracting(BookResponse::title)
                .containsExactly("Clean Code", "Clean Architecture");
    }

    @Test
    void createAuthor_shouldReturn201() {
        ResponseEntity<AuthorResponse> resp = rest.postForEntity(
                "/v1/library/authors",
                Map.of("name", "Kent Beck"),
                AuthorResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().id()).isNotNull();
        assertThat(resp.getBody().name()).isEqualTo("Kent Beck");
        assertThat(resp.getBody().books()).isEmpty();
    }

    @Test
    void addBook_shouldAttachBookToAuthor() {
        ResponseEntity<AuthorResponse> authorResp = rest.postForEntity(
                "/v1/library/authors",
                Map.of("name", "Kent Beck"),
                AuthorResponse.class
        );

        Long authorId = authorResp.getBody().id();

        ResponseEntity<BookResponse> bookResp = rest.postForEntity(
                "/v1/library/authors/" + authorId + "/books",
                Map.of("title", "Test-Driven Development"),
                BookResponse.class
        );

        assertThat(bookResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(bookResp.getBody()).isNotNull();
        assertThat(bookResp.getBody().id()).isNotNull();
        assertThat(bookResp.getBody().title()).isEqualTo("Test-Driven Development");

        ResponseEntity<AuthorResponse> fetchResp = rest.getForEntity(
                "/v1/library/authors/" + authorId,
                AuthorResponse.class
        );

        assertThat(fetchResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetchResp.getBody().books()).extracting(BookResponse::title)
                .containsExactly("Test-Driven Development");
    }

    @Test
    void authorById_shouldReturn404_whenMissing() {
        ResponseEntity<String> resp = rest.exchange(
                "/v1/library/authors/999999",
                HttpMethod.GET,
                null,
                String.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
