package org.example.streams.creation;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Demonstrates every standard way to <b>create</b> a stream.
 * <p>
 * A stream is not a data structure — it carries no storage. It is a view over a
 * source (array, collection, generator function, range, ...) that you pipe
 * operations onto. The methods below each return a freshly built stream,
 * materialised into a {@code List}/value only so the result is printable.
 */
public class StreamCreation {

    /**
     * {@code Stream.of(T...)} — a fixed stream from explicit values.
     * The simplest source when the elements are known at the call site.
     *
     * @return the three given colours
     */
    public static List<String> fromValues() {
        return Stream.of("red", "green", "blue")
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.empty()} — a stream with zero elements. Useful as a neutral
     * return value instead of {@code null}, so callers can pipe safely.
     *
     * @return empty list (the empty stream collected)
     */
    public static List<String> empty() {
        return Stream.<String>empty()
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.ofNullable(T)} — a stream of 0 or 1 elements: empty when the
     * argument is {@code null}, single-element otherwise. Avoids null checks
     * before flat-mapping.
     *
     * @return one element for the non-null input, none for null
     * @since 9
     */
    public static List<String> ofNullable() {
        String maybeNull = null;
        long emptyCount = Stream.ofNullable(maybeNull).count();
        return Stream.ofNullable("present")
                .map(s -> s + " (null-case size=" + emptyCount + ")")
                .collect(Collectors.toList());
    }

    /**
     * {@code Arrays.stream(T[])} — a stream backed by an array. The primitive
     * overloads ({@code int[]}, ...) return primitive streams.
     *
     * @return the array elements
     */
    public static List<Integer> fromArray() {
        Integer[] arr = {10, 20, 30, 40};
        return Arrays.stream(arr)
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.iterate(seed, next)} — an <b>infinite</b> stream produced by
     * repeatedly applying {@code next} to the previous element. Must be bounded
     * (here with {@code limit}) or it never terminates.
     *
     * @return first 5 powers of two: 1, 2, 4, 8, 16
     */
    public static List<Integer> iterateInfinite() {
        return Stream.iterate(1, n -> n * 2)
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.iterate(seed, hasNext, next)} — bounded 3-arg form: it stops
     * when {@code hasNext} returns false, just like a {@code for} loop. No
     * {@code limit} needed.
     *
     * @return even numbers below 10: 0, 2, 4, 6, 8
     * @since 9
     */
    public static List<Integer> iterateBounded() {
        return Stream.iterate(0, n -> n < 10, n -> n + 2)
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.generate(Supplier)} — an infinite stream where each element
     * comes from a supplier (ignores the previous value). Good for constants or
     * random data. Must be bounded.
     *
     * @return five copies of "x"
     */
    public static List<String> generate() {
        return Stream.generate(() -> "x")
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.concat(a, b)} — lazily concatenates two streams into one,
     * elements of {@code a} followed by elements of {@code b}.
     *
     * @return [a, b, c, d]
     */
    public static List<String> concat() {
        Stream<String> first = Stream.of("a", "b");
        Stream<String> second = Stream.of("c", "d");
        return Stream.concat(first, second)
                .collect(Collectors.toList());
    }

    /**
     * {@code Stream.builder()} — imperatively add elements, then {@code build()}.
     * Handy when elements are produced by branching logic rather than a source.
     *
     * @return conditionally built list
     */
    public static List<String> builder() {
        Stream.Builder<String> b = Stream.builder();
        b.add("always");
        if (System.currentTimeMillis() > 0) {   // always true — illustrative
            b.add("conditional");
        }
        return b.build().collect(Collectors.toList());
    }

    /**
     * {@code IntStream.range(start, end)} / {@code rangeClosed(start, end)} —
     * primitive int streams over a range. {@code range} excludes {@code end};
     * {@code rangeClosed} includes it. Avoids boxing and off-by-one loops.
     *
     * @return "range[1,4)=" plus "rangeClosed[1,4]=" element lists
     */
    public static String intRange() {
        List<Integer> half = IntStream.range(1, 4).boxed().collect(Collectors.toList());
        List<Integer> closed = IntStream.rangeClosed(1, 4).boxed().collect(Collectors.toList());
        return "range" + half + " rangeClosed" + closed;
    }

    /**
     * {@code String.chars()} — an {@link IntStream} of UTF-16 code units of a
     * string. Map back to {@code char} to work with letters.
     *
     * @return characters of "Java" as strings
     */
    public static List<String> fromStringChars() {
        return "Java".chars()
                .mapToObj(c -> String.valueOf((char) c))
                .collect(Collectors.toList());
    }

    /**
     * {@code Pattern.splitAsStream(CharSequence)} — split text into a stream of
     * tokens lazily (unlike {@code String.split}, which builds an array eagerly).
     *
     * @return non-blank CSV tokens, trimmed
     */
    public static List<String> splitAsStream() {
        return Pattern.compile(",")
                .splitAsStream("apple, banana ,  cherry")
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /** Runs every creation demo. */
    public static void main(String[] args) {
        System.out.println("of:            " + fromValues());
        System.out.println("empty:         " + empty());
        System.out.println("ofNullable:    " + ofNullable());
        System.out.println("Arrays.stream: " + fromArray());
        System.out.println("iterate(2-arg):" + iterateInfinite());
        System.out.println("iterate(3-arg):" + iterateBounded());
        System.out.println("generate:      " + generate());
        System.out.println("concat:        " + concat());
        System.out.println("builder:       " + builder());
        System.out.println("IntStream.range:" + intRange());
        System.out.println("String.chars:  " + fromStringChars());
        System.out.println("splitAsStream: " + splitAsStream());
    }
}
