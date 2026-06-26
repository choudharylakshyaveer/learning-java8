package org.example.streams.intermediate;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Intermediate operations that <b>transform or reshape</b> elements:
 * {@code map}, {@code mapToInt}/{@code mapToLong}/{@code mapToDouble},
 * {@code mapToObj}, {@code flatMap}, {@code flatMapToInt}, and the primitive
 * bridges {@code boxed}, {@code asLongStream}, {@code asDoubleStream}.
 * <p>
 * {@code map} is 1:1 (one input → one output). {@code flatMap} is 1:many (one
 * input → a stream that gets flattened into the result).
 */
public class Mapping {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code map(Function)} — transform each element into exactly one new
     * element, possibly of a different type. Element count is preserved.
     *
     * @return uppercased names
     */
    public static List<String> map() {
        return EMPLOYEES.stream()
                .map(e -> e.getName().toUpperCase())
                .collect(Collectors.toList());
    }

    /**
     * {@code mapToInt(ToIntFunction)} — specialise to a primitive
     * {@link IntStream}. Removes {@code Integer} boxing and exposes numeric
     * terminals ({@code sum}, {@code average}). Siblings: {@code mapToLong},
     * {@code mapToDouble}.
     *
     * @return total of all ages (an int terminal on the IntStream)
     */
    public static int mapToInt() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .sum();
    }

    /**
     * {@code mapToObj(IntFunction)} — the bridge back from a primitive stream to
     * an object {@code Stream<T>}.
     *
     * @return age labels built from an IntStream
     */
    public static List<String> mapToObj() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .mapToObj(age -> "age:" + age)
                .collect(Collectors.toList());
    }

    /**
     * {@code flatMap(Function)} — map each element to a <i>stream</i>, then
     * flatten all those streams into one. Use it to expand or to merge nested
     * collections. Here each department string is exploded into its letters.
     *
     * @return distinct letters across all department names
     */
    public static List<Character> flatMap() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .distinct()
                .flatMap(dep -> dep.chars().mapToObj(c -> (char) c))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * {@code flatMapToInt(Function)} — like {@code flatMap} but the mapper yields
     * an {@link IntStream}, and the result is a flattened {@code IntStream}.
     *
     * @return total number of characters across all (distinct) department names
     */
    public static long flatMapToInt() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .distinct()
                .flatMapToInt(String::chars)
                .count();
    }

    /**
     * {@code boxed()} — convert a primitive stream to its wrapper
     * {@code Stream<Integer>} so object collectors apply.
     *
     * @return ages as a boxed list
     */
    public static List<Integer> boxed() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .boxed()
                .collect(Collectors.toList());
    }

    /**
     * {@code asLongStream()} / {@code asDoubleStream()} — widen a primitive
     * stream without boxing: {@code int} → {@code long} → {@code double}.
     *
     * @return "longSum=... doubleAvg=..." computed via the widened streams
     */
    public static String widen() {
        long longSum = IntStream.of(1, 2, 3).asLongStream().sum();
        double doubleAvg = IntStream.of(1, 2, 3).asDoubleStream().average().orElse(0);
        // LongStream can also widen straight to double:
        double fromLong = LongStream.of(10, 20).asDoubleStream().sum();
        double total = DoubleStream.of(fromLong).sum();
        return "longSum=" + longSum + " doubleAvg=" + doubleAvg + " longWidened=" + total;
    }

    /** Runs every mapping demo. */
    public static void main(String[] args) {
        System.out.println("map (upper):     " + map());
        System.out.println("mapToInt (ageSum):" + mapToInt());
        System.out.println("mapToObj:        " + mapToObj());
        System.out.println("flatMap (letters):" + flatMap());
        System.out.println("flatMapToInt:    " + flatMapToInt() + " chars");
        System.out.println("boxed:           " + boxed());
        System.out.println("widen:           " + widen());
    }
}
