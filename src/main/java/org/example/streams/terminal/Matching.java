package org.example.streams.terminal;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.Optional;

/**
 * Terminal operations that <b>test</b> or <b>search</b>:
 * {@code anyMatch}, {@code allMatch}, {@code noneMatch}, {@code findFirst},
 * {@code findAny}. All five <b>short-circuit</b> — they stop as soon as the
 * answer is known, so they are cheap even on large sources.
 */
public class Matching {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code anyMatch(Predicate)} — {@code true} if at least one element
     * matches. Stops at the first match. On an empty stream: {@code false}.
     *
     * @return whether any employee is in Research
     */
    public static boolean anyMatch() {
        return EMPLOYEES.stream().anyMatch(e -> e.getDepartName().equals("Research"));
    }

    /**
     * {@code allMatch(Predicate)} — {@code true} if every element matches. Stops
     * at the first <i>failure</i>. <b>Vacuously true</b> on an empty stream.
     *
     * @return whether all salaries are positive
     */
    public static boolean allMatch() {
        return EMPLOYEES.stream().allMatch(e -> e.getSalary() > 0);
    }

    /**
     * {@code noneMatch(Predicate)} — {@code true} if no element matches; the
     * logical negation of {@code anyMatch}. Stops at the first match.
     *
     * @return whether nobody is under 18
     */
    public static boolean noneMatch() {
        return EMPLOYEES.stream().noneMatch(e -> e.getAge() < 18);
    }

    /**
     * {@code findFirst()} — the first element in <b>encounter order</b>, wrapped
     * in an {@link Optional} (empty if the stream is empty). Deterministic even
     * for parallel streams.
     *
     * @return the first employee whose salary exceeds 40000
     */
    public static Optional<Employee> findFirst() {
        return EMPLOYEES.stream()
                .filter(e -> e.getSalary() > 40000)
                .findFirst();
    }

    /**
     * {@code findAny()} — <b>any</b> matching element. On a sequential stream
     * this is effectively {@code findFirst}; on a parallel stream it may return
     * a different element, trading determinism for speed.
     *
     * @return any employee whose salary exceeds 40000
     */
    public static Optional<Employee> findAny() {
        return EMPLOYEES.parallelStream()
                .filter(e -> e.getSalary() > 40000)
                .findAny();
    }

    /** Runs every matching demo. */
    public static void main(String[] args) {
        System.out.println("anyMatch (Research): " + anyMatch());
        System.out.println("allMatch (sal>0):    " + allMatch());
        System.out.println("noneMatch (age<18):  " + noneMatch());
        System.out.println("findFirst (>40k):    " + findFirst().map(Employee::getName).orElse("-"));
        System.out.println("findAny (>40k):      " + findAny().map(Employee::getName).orElse("-"));
    }
}
