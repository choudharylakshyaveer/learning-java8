package org.example.streams.intermediate;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Intermediate operations that <b>order or observe</b> the stream:
 * {@code sorted} (natural and comparator forms) and {@code peek}.
 * <p>
 * {@code sorted} is stateful — it must buffer the entire stream before emitting
 * anything, so it never terminates on an infinite stream. {@code peek} is a
 * pass-through for side effects, primarily a debugging aid.
 */
public class Ordering {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code sorted()} — sort by <b>natural order</b>; elements must implement
     * {@link Comparable} or a {@code ClassCastException} is thrown at runtime.
     *
     * @return distinct departments sorted alphabetically
     */
    public static List<String> sortedNatural() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * {@code sorted(Comparator)} — sort by an explicit comparator. Compose with
     * {@link Comparator#comparing}, {@code thenComparing}, {@code reversed} for
     * multi-key ordering. Here: department ascending, then salary descending.
     *
     * @return "name/dept/salary" rows in the composed order
     */
    public static List<String> sortedComparator() {
        return EMPLOYEES.stream()
                .sorted(Comparator.comparing(Employee::getDepartName)
                        .thenComparing(Comparator.comparingDouble(Employee::getSalary).reversed()))
                .map(e -> e.getName() + "/" + e.getDepartName() + "/" + e.getSalary())
                .collect(Collectors.toList());
    }

    /**
     * {@code peek(Consumer)} — observe each element as it passes, returning it
     * unchanged. Because streams are lazy, {@code peek} only fires for elements
     * the terminal actually consumes — combine with {@code limit} to see this.
     * Do not use {@code peek} for business logic; use {@code map}/{@code forEach}.
     *
     * @return first 3 names, having logged each as it flowed past
     */
    public static List<String> peek() {
        return EMPLOYEES.stream()
                .peek(e -> System.out.println("  peek source -> " + e.getName()))
                .map(Employee::getName)
                .limit(3)   // only 3 elements are pulled, so only 3 peeks fire
                .collect(Collectors.toList());
    }

    /** Runs every ordering demo. */
    public static void main(String[] args) {
        System.out.println("sorted (natural):    " + sortedNatural());
        System.out.println("sorted (comparator):");
        sortedComparator().forEach(r -> System.out.println("  " + r));
        System.out.println("peek (lazy, limit 3):");
        System.out.println("  result -> " + peek());
    }
}
