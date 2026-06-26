package org.example.streams.terminal;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Terminal operations that <b>fold the stream into a single value</b>:
 * the three {@code reduce} overloads, plus {@code count}, {@code min}, and
 * {@code max} (which are themselves specialised reductions).
 *
 * <h2>The three faces of {@code reduce}</h2>
 * <ol>
 *   <li>{@code reduce(BinaryOperator)} → {@link Optional} (no identity).</li>
 *   <li>{@code reduce(identity, BinaryOperator)} → a value (identity is the
 *       result for an empty stream and the seed otherwise).</li>
 *   <li>{@code reduce(identity, accumulator, combiner)} → a value whose type may
 *       differ from the element type; the combiner merges partial results when
 *       running in parallel.</li>
 * </ol>
 */
public class Reduction {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code reduce(BinaryOperator)} — identity-less fold. Returns
     * {@link Optional} because an empty stream yields no value.
     *
     * @return the alphabetically-last name
     */
    public static Optional<String> reduceNoIdentity() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .reduce((a, b) -> a.compareTo(b) >= 0 ? a : b);
    }

    /**
     * {@code reduce(identity, BinaryOperator)} — fold from an identity value.
     * The identity must satisfy {@code op(identity, x) == x}. Always returns a
     * value, never {@code Optional}.
     *
     * @return total salary (identity 0.0)
     */
    public static double reduceWithIdentity() {
        return EMPLOYEES.stream()
                .map(Employee::getSalary)
                .reduce(0.0, Double::sum);
    }

    /**
     * {@code reduce(identity, accumulator, combiner)} — the result type
     * ({@code Integer}) differs from the element type ({@code Employee}). The
     * <b>accumulator</b> folds an element into the partial result; the
     * <b>combiner</b> merges two partial results (used by parallel streams).
     *
     * @return total length of all names
     */
    public static int reduceWithCombiner() {
        return EMPLOYEES.stream()
                .reduce(0,
                        (sum, e) -> sum + e.getName().length(),  // accumulator
                        Integer::sum);                            // combiner
    }

    /**
     * {@code count()} — number of elements as a {@code long}. Equivalent to
     * {@code reduce(0L, (n, e) -> n + 1, Long::sum)} but optimised; on a sized,
     * side-effect-free pipeline the JDK may compute it without traversal.
     *
     * @return count of Sales employees
     */
    public static long count() {
        return EMPLOYEES.stream()
                .filter(e -> e.getDepartName().equals("Sales"))
                .count();
    }

    /**
     * {@code min(Comparator)} — the smallest element per the comparator, as an
     * {@link Optional}. A reduction that keeps the lesser of each pair.
     *
     * @return youngest employee
     */
    public static Optional<Employee> min() {
        return EMPLOYEES.stream()
                .min(Comparator.comparingInt(Employee::getAge));
    }

    /**
     * {@code max(Comparator)} — the largest element per the comparator.
     *
     * @return oldest employee
     */
    public static Optional<Employee> max() {
        return EMPLOYEES.stream()
                .max(Comparator.comparingInt(Employee::getAge));
    }

    /** Runs every reduction demo. */
    public static void main(String[] args) {
        System.out.println("reduce (no identity, last name): " + reduceNoIdentity().orElse("-"));
        System.out.println("reduce (identity, total salary): " + reduceWithIdentity());
        System.out.println("reduce (combiner, name length):  " + reduceWithCombiner());
        System.out.println("count (Sales):                   " + count());
        System.out.println("min (youngest):                  " + min().map(Employee::getName).orElse("-"));
        System.out.println("max (oldest):                    " + max().map(Employee::getName).orElse("-"));
    }
}
