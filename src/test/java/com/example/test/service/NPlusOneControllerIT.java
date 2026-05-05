package com.example.test.service;

import com.example.task.DemoApplication;
import com.example.task.nplusone.dto.NPlusOneAuthorsResponse;
import com.example.test.BaseMongoIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = DemoApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NPlusOneControllerIT extends BaseMongoIT {

    @Autowired TestRestTemplate rest;

    @Test
    void authors_shouldExposeUnsolvedNPlusOneQueryCount() {
        ResponseEntity<NPlusOneAuthorsResponse> resp = rest.getForEntity(
                "/v1/nplusone/authors",
                NPlusOneAuthorsResponse.class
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
}
