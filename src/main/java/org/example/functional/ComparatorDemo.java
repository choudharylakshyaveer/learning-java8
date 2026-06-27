package org.example.functional;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The Java 8 {@link Comparator} factory and default methods that power
 * {@code sorted(...)}, {@code min}/{@code max}, and {@code TreeMap}/{@code TreeSet}.
 * Before Java 8 a comparator was an anonymous class; now it composes from small
 * pieces.
 *
 * <h2>Building blocks</h2>
 * <ul>
 *   <li>{@code comparing(keyExtractor)} — sort by an extracted key.</li>
 *   <li>{@code comparingInt}/{@code Long}/{@code Double} — primitive, no boxing.</li>
 *   <li>{@code thenComparing(...)} — tie-breakers, chained.</li>
 *   <li>{@code reversed()} — invert order.</li>
 *   <li>{@code naturalOrder()} / {@code reverseOrder()} — for {@code Comparable}.</li>
 *   <li>{@code nullsFirst(cmp)} / {@code nullsLast(cmp)} — null-tolerant.</li>
 * </ul>
 */
public class ComparatorDemo {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code comparing(keyExtractor)} — the primary factory. Here: sort by name.
     *
     * @return names in alphabetical order
     */
    public static List<String> comparing() {
        return EMPLOYEES.stream()
                .sorted(Comparator.comparing(Employee::getName))
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    /**
     * {@code comparingDouble} + {@code reversed()} — primitive key extractor for
     * no boxing, then invert to get descending order.
     *
     * @return names ordered by salary, highest first
     */
    public static List<String> comparingReversed() {
        return EMPLOYEES.stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    /**
     * {@code thenComparing} — multi-key ordering. Primary key department
     * (ascending); ties broken by age (ascending). Chain as many as needed.
     *
     * @return "name/dept/age" rows in the composed order
     */
    public static List<String> thenComparing() {
        return EMPLOYEES.stream()
                .sorted(Comparator.comparing(Employee::getDepartName)
                        .thenComparingInt(Employee::getAge))
                .map(e -> e.getName() + "/" + e.getDepartName() + "/" + e.getAge())
                .collect(Collectors.toList());
    }

    /**
     * {@code naturalOrder()} and {@code reverseOrder()} — ready-made comparators
     * for {@link Comparable} elements, handy as method arguments.
     *
     * @return "natural=.. reverse=.." first elements of sorted department names
     */
    public static String naturalReverse() {
        List<String> deps = EMPLOYEES.stream().map(Employee::getDepartName).distinct().collect(Collectors.toList());
        String nat = deps.stream().sorted(Comparator.naturalOrder()).findFirst().orElse("-");
        String rev = deps.stream().sorted(Comparator.reverseOrder()).findFirst().orElse("-");
        return "natural=" + nat + " reverse=" + rev;
    }

    /**
     * {@code nullsFirst(cmp)} — a null-tolerant comparator: nulls sort ahead of
     * non-nulls, and non-nulls compare by the wrapped comparator. ({@code nullsLast}
     * is the mirror image.) Without this, sorting a list containing {@code null}
     * throws {@link NullPointerException}.
     *
     * @return a list with a null sorted to the front
     */
    public static List<String> nullsFirst() {
        List<String> withNull = new java.util.ArrayList<>(List.of("banana", "apple"));
        withNull.add(null);
        withNull.sort(Comparator.nullsFirst(Comparator.naturalOrder()));
        return withNull;
    }

    /** Runs every comparator demo. */
    public static void main(String[] args) {
        System.out.println("comparing (name):     " + comparing());
        System.out.println("comparing reversed:   " + comparingReversed());
        System.out.println("thenComparing:        " + thenComparing());
        System.out.println("natural/reverse:      " + naturalReverse());
        System.out.println("nullsFirst:           " + nullsFirst());
    }
}
