package com.example.task.nplusone.controller;

import com.example.task.nplusone.dto.NPlusOneAuthorsResponse;
import com.example.task.nplusone.service.NPlusOneDemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/nplusone")
public class NPlusOneController {

    private final NPlusOneDemoService service;

    public NPlusOneController(NPlusOneDemoService service) {
        this.service = service;
    }

    @GetMapping("/authors")
    public NPlusOneAuthorsResponse authors() {
        return service.getAuthorsWithUnsolvedNPlusOne();
    }
}
