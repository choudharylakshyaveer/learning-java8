package org.example.streams.problems;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Classic stream interview/practice problems solved with Java streams.
 */
public class StreamProblems {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * Finds the employee with the <b>second highest salary</b>.
     * <p>
     * "Second highest" is interpreted over <b>distinct</b> salary values: if two
     * employees share the top salary, the second highest is the next lower
     * salary, not a tie of the top. When several employees share that
     * second-highest salary, <b>any one</b> of them may be returned.
     *
     * <h3>Way 1 — TreeMap(salary → employee) desc, skip one (ACTIVE)</h3>
     * Collect into a salary-keyed {@link TreeMap} ordered descending; duplicate
     * salaries collapse to one entry (any employee kept), then {@code skip(1)}
     * past the top and take the next.
     *
     * <h3>Way 2 — distinct salaries, then map back</h3>
     * <pre>{@code
     * double secondSalary = EMPLOYEES.stream()
     *         .map(Employee::getSalary)
     *         .distinct()
     *         .sorted(Comparator.reverseOrder())
     *         .skip(1)
     *         .findFirst()
     *         .orElseThrow();
     * return EMPLOYEES.stream()
     *         .filter(e -> e.getSalary() == secondSalary)
     *         .findAny();
     * }</pre>
     *
     * <h3>Way 3 — sort employees desc by salary, distinct salary, skip</h3>
     * <pre>{@code
     * return EMPLOYEES.stream()
     *         .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
     *         .filter(distinctBy(Employee::getSalary)) // stateful helper
     *         .skip(1)
     *         .findFirst();
     * }</pre>
     *
     * <h3>Way 4 — single-pass manual scan, O(n), no sort</h3>
     * <pre>{@code
     * Employee first = null, second = null;
     * for (Employee e : EMPLOYEES) {
     *     if (first == null || e.getSalary() > first.getSalary()) {
     *         second = first; first = e;
     *     } else if (e.getSalary() < first.getSalary()
     *             && (second == null || e.getSalary() > second.getSalary())) {
     *         second = e;
     *     }
     * }
     * return Optional.ofNullable(second);
     * }</pre>
     *
     * <h3>Way 5 — limit(2) on distinct desc salaries, reduce to the lower</h3>
     * <pre>{@code
     * return EMPLOYEES.stream()
     *         .map(Employee::getSalary).distinct()
     *         .sorted(Comparator.reverseOrder())
     *         .limit(2)
     *         .reduce((a, b) -> b)           // keep the second of the two
     *         .flatMap(sal -> EMPLOYEES.stream().filter(e -> e.getSalary() == sal).findAny());
     * }</pre>
     *
     * @return an employee earning the second-highest distinct salary, or
     *         {@link Optional#empty()} if fewer than two distinct salaries exist
     */
    public static Optional<Employee> findSecondHighestSalaryEmployee() {
        return EMPLOYEES.stream()
                .collect(Collectors.toMap(
                        Employee::getSalary,                              // key: salary
                        e -> e,                                           // value: an employee
                        (a, b) -> a,                                      // same salary -> keep any
                        () -> new TreeMap<>(Comparator.reverseOrder())))  // sorted desc
                .values().stream()
                .skip(1)        // drop the highest
                .findFirst();   // next = second highest
    }

    /** Demonstrates the problems. */
    public static void main(String[] args) {
        Optional<Employee> second = findSecondHighestSalaryEmployee();
        System.out.println("Second highest salary employee: "
                + second.map(e -> e.getName() + " (" + e.getSalary() + ")").orElse("none"));
    }
}
