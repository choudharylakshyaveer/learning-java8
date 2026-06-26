package org.example.dao;

import org.example.Tag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TagDAO {

    private final Map<Integer, Tag> store = new HashMap<>();

    public void save(Tag tag) {
        store.put(tag.getId(), tag);
    }

    public Optional<Tag> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Tag> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Tag> findByCategory(String category) {
        List<Tag> result = new ArrayList<>();
        for (Tag t : store.values()) {
            if (t.getCategory().equalsIgnoreCase(category)) {
                result.add(t);
            }
        }
        return result;
    }

    public void update(Tag tag) {
        if (!store.containsKey(tag.getId())) {
            throw new IllegalArgumentException("Tag not found: " + tag.getId());
        }
        store.put(tag.getId(), tag);
    }

    public boolean delete(int id) {
        return store.remove(id) != null;
    }
}
