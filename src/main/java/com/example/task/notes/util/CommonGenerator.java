package com.example.task.notes.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CommonGenerator {

    public String uuid() {
        return UUID.randomUUID().toString();
    }
}
