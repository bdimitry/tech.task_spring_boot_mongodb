package com.example.test.service;

import com.example.task.library.controller.LibraryController;
import com.example.task.library.service.LibraryService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryArchitectureTest {

    @Test
    void controllerShouldDependOnLibraryServiceInterface() {
        assertThat(LibraryController.class.getDeclaredConstructors()).hasSize(1);
        assertThat(LibraryController.class.getDeclaredConstructors()[0].getParameterTypes())
                .containsExactly(LibraryService.class);
    }
}
