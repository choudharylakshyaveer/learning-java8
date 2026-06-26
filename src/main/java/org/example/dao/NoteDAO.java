package org.example.dao;

import org.example.Note;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NoteDAO {

    private final Map<Integer, Note> store = new HashMap<>();

    public void save(Note note) {
        store.put(note.getId(), note);
    }

    public Optional<Note> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Note> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Note> findByTagId(int tagId) {
        List<Note> result = new ArrayList<>();
        for (Note n : store.values()) {
            if (n.getTagId() == tagId) {
                result.add(n);
            }
        }
        return result;
    }

    public List<Note> findByTagName(String tagName) {
        List<Note> result = new ArrayList<>();
        for (Note n : store.values()) {
            if (n.getTagName().equalsIgnoreCase(tagName)) {
                result.add(n);
            }
        }
        return result;
    }

    public void update(Note note) {
        if (!store.containsKey(note.getId())) {
            throw new IllegalArgumentException("Note not found: " + note.getId());
        }
        store.put(note.getId(), note);
    }

    public boolean delete(int id) {
        return store.remove(id) != null;
    }
}
