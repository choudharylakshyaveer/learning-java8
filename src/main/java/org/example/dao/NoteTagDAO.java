package org.example.dao;

import org.example.Note;
import org.example.Tag;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Cross-reference DAO: resolves Notes with their full Tag objects.
 * Depends on NoteDAO and TagDAO.
 */
public class NoteTagDAO {

    private final NoteDAO noteDAO;
    private final TagDAO tagDAO;

    public NoteTagDAO(NoteDAO noteDAO, TagDAO tagDAO) {
        this.noteDAO = noteDAO;
        this.tagDAO = tagDAO;
    }

    /** Returns all notes that belong to a given tag id, with tag info attached. */
    public Map<Note, Optional<Tag>> findNotesWithTag(int tagId) {
        List<Note> notes = noteDAO.findByTagId(tagId);
        Map<Note, Optional<Tag>> result = new LinkedHashMap<>();
        for (Note note : notes) {
            result.put(note, tagDAO.findById(note.getTagId()));
        }
        return result;
    }

    /** Returns all notes under tags of a given category. */
    public List<Note> findNotesByTagCategory(String category) {
        List<Tag> tags = tagDAO.findByCategory(category);
        List<Note> result = new ArrayList<>();
        for (Tag tag : tags) {
            result.addAll(noteDAO.findByTagId(tag.getId()));
        }
        return result;
    }

    /** Returns a flat summary: tagName → list of notes with that tag. */
    public Map<String, List<Note>> groupNotesByTagName() {
        Map<String, List<Note>> grouped = new LinkedHashMap<>();
        for (Tag tag : tagDAO.findAll()) {
            List<Note> notes = noteDAO.findByTagId(tag.getId());
            if (!notes.isEmpty()) {
                grouped.put(tag.getName(), notes);
            }
        }
        return grouped;
    }
}
