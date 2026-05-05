package com.example.task.notes.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Data
@Document("notes")
@CompoundIndexes({
        @CompoundIndex(name = "user_created_idx", def = "{'userId': 1, 'createdDate': -1}"),
        @CompoundIndex(name = "user_tags_created_idx", def = "{'userId': 1, 'tags': 1, 'createdDate': -1}")
})
public class Note {

    @Indexed
    private String userId;

    @Id
    private String id;

    private String title;
    private Instant createdDate;
    private String text;
    private Set<Tag> tags = new HashSet<>();

}
