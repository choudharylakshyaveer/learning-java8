package org.example.dao.data;

import org.example.Note;
import org.example.dao.NoteDAO;

import java.util.List;

/**
 * Seed data for NoteDAO. 12 entries. tagId references TagData ids.
 */
public class NoteData {

    public static List<Note> sample() {
        return List.of(
                Note.builder().id(1).tagName("urgent").tagId(1).build(),
                Note.builder().id(2).tagName("backend").tagId(2).build(),
                Note.builder().id(3).tagName("frontend").tagId(3).build(),
                Note.builder().id(4).tagName("urgent").tagId(1).build(),
                Note.builder().id(5).tagName("research").tagId(4).build(),
                Note.builder().id(6).tagName("backend").tagId(2).build(),
                Note.builder().id(7).tagName("design").tagId(5).build(),
                Note.builder().id(8).tagName("bug").tagId(6).build(),
                Note.builder().id(9).tagName("frontend").tagId(3).build(),
                Note.builder().id(10).tagName("research").tagId(4).build(),
                Note.builder().id(11).tagName("bug").tagId(6).build(),
                Note.builder().id(12).tagName("design").tagId(5).build()
        );
    }

    public static void load(NoteDAO dao) {
        sample().forEach(dao::save);
    }
}
