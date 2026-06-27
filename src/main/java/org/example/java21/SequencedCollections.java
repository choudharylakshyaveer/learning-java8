package org.example.java21;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.SequencedSet;

/**
 * <b>Sequenced Collections</b> (JEP 431, final in Java 21).
 * <p>
 * Before 21 there was no common type for "a collection with a defined encounter
 * order and two ends". Getting the last element of a {@code List} meant
 * {@code list.get(list.size()-1)}; a {@code LinkedHashSet} had no clean way at
 * all. Java 21 adds three interfaces:
 * <ul>
 *   <li>{@link SequencedCollection} - {@code getFirst}, {@code getLast},
 *       {@code addFirst}, {@code addLast}, {@code removeFirst}, {@code removeLast},
 *       {@code reversed()}.</li>
 *   <li>{@link SequencedSet} - a {@code SequencedCollection} that is also a Set.</li>
 *   <li>{@link SequencedMap} - {@code firstEntry}, {@code lastEntry},
 *       {@code putFirst}, {@code putLast}, {@code pollFirstEntry},
 *       {@code sequencedKeySet}, {@code reversed()}.</li>
 * </ul>
 * {@code reversed()} returns a <b>view</b>: it reflects the original and is O(1).
 */
public class SequencedCollections {

    /**
     * {@code SequencedCollection} over a {@link List}: uniform first/last access
     * and a reversed view, no index arithmetic.
     *
     * @return "first=.. last=.. reversed=.." for a sample list
     */
    public static String onList() {
        SequencedCollection<String> seq = new ArrayList<>(List.of("a", "b", "c", "d"));
        seq.addFirst("z");   // -> [z, a, b, c, d]
        seq.addLast("e");    // -> [z, a, b, c, d, e]
        String first = seq.getFirst();
        String last = seq.getLast();
        List<String> reversed = seq.reversed().stream().toList();
        return "first=" + first + " last=" + last + " reversed=" + reversed;
    }

    /**
     * {@code SequencedSet} over a {@link LinkedHashSet}: insertion order is kept,
     * and now both ends and a reversed view are directly reachable.
     *
     * @return "first=.. last=.. reversed=.."
     */
    public static String onSet() {
        SequencedSet<Integer> set = new LinkedHashSet<>(List.of(10, 20, 30));
        set.addFirst(5);    // -> [5, 10, 20, 30]
        int first = set.getFirst();
        int last = set.getLast();
        List<Integer> reversed = set.reversed().stream().toList();
        return "first=" + first + " last=" + last + " reversed=" + reversed;
    }

    /**
     * {@code SequencedMap} over a {@link LinkedHashMap}: ordered entries with
     * first/last access, ordered put, and a reversed view.
     *
     * @return "firstEntry=.. lastEntry=.. reversedKeys=.."
     */
    public static String onMap() {
        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("b", 2);
        map.put("c", 3);
        map.putFirst("a", 1);   // -> {a=1, b=2, c=3}
        map.putLast("d", 4);    // -> {a=1, b=2, c=3, d=4}
        var firstEntry = map.firstEntry();
        var lastEntry = map.lastEntry();
        var reversedKeys = map.reversed().sequencedKeySet().stream().toList();
        return "firstEntry=" + firstEntry + " lastEntry=" + lastEntry
                + " reversedKeys=" + reversedKeys;
    }

    /**
     * {@code reversed()} is a live <b>view</b>, not a copy: mutating it changes
     * the backing collection. Here removing the first of the reversed view
     * removes the last of the original.
     *
     * @return original list after removing via the reversed view
     */
    public static List<String> reversedIsAView() {
        SequencedCollection<String> seq = new ArrayList<>(List.of("p", "q", "r"));
        seq.reversed().removeFirst();   // removes "r" (the original's last)
        return seq.stream().toList();
    }

    /** Runs every sequenced-collection demo. */
    public static void main(String[] args) {
        System.out.println("List:   " + onList());
        System.out.println("Set:    " + onSet());
        System.out.println("Map:    " + onMap());
        System.out.println("view:   " + reversedIsAView());
    }
}
