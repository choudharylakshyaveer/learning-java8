package org.example.dao.data;

import org.example.Tag;
import org.example.dao.TagDAO;

import java.util.List;

/**
 * Seed data for TagDAO. 10 entries. ids align with NoteData tagId references.
 */
public class TagData {

    public static List<Tag> sample() {
        return List.of(
                new Tag(1, "urgent", "priority"),
                new Tag(2, "backend", "engineering"),
                new Tag(3, "frontend", "engineering"),
                new Tag(4, "research", "discovery"),
                new Tag(5, "design", "creative"),
                new Tag(6, "bug", "engineering"),
                new Tag(7, "documentation", "writing"),
                new Tag(8, "low-priority", "priority"),
                new Tag(9, "testing", "engineering"),
                new Tag(10, "review", "process")
        );
    }

    public static void load(TagDAO dao) {
        sample().forEach(dao::save);
    }
}
