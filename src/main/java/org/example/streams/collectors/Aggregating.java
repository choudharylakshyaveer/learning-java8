package org.example.streams.collectors;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Numeric and reducing collectors: {@code counting}, {@code summingInt}/
 * {@code Long}/{@code Double}, {@code averagingInt}/{@code Long}/{@code Double},
 * {@code summarizingInt}/{@code Long}/{@code Double}, {@code minBy},
 * {@code maxBy}, and the three {@code reducing} overloads.
 * <p>
 * Each of these can stand alone or serve as a <b>downstream</b> collector inside
 * {@code groupingBy}/{@code partitioningBy} — that is their main use.
 */
public class Aggregating {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code counting()} — number of elements, as a {@code Long}. Most useful as
     * a downstream collector ({@code groupingBy(x, counting())}).
     *
     * @return total employees
     */
    public static long counting() {
        return EMPLOYEES.stream().collect(Collectors.counting());
    }

    /**
     * {@code summingDouble(mapper)} — sum a {@code double} property. Siblings
     * {@code summingInt}/{@code summingLong} for integral properties.
     *
     * @return total salary bill
     */
    public static double summingDouble() {
        return EMPLOYEES.stream().collect(Collectors.summingDouble(Employee::getSalary));
    }

    /**
     * {@code averagingInt(mapper)} — mean of an {@code int} property, returned as
     * a {@code Double}. Siblings {@code averagingLong}/{@code averagingDouble}.
     *
     * @return average age
     */
    public static double averagingInt() {
        return EMPLOYEES.stream().collect(Collectors.averagingInt(Employee::getAge));
    }

    /**
     * {@code summarizingDouble(mapper)} — count, sum, min, max, average of a
     * property in one pass, as a {@link DoubleSummaryStatistics}.
     *
     * @return salary statistics
     */
    public static DoubleSummaryStatistics summarizingDouble() {
        return EMPLOYEES.stream().collect(Collectors.summarizingDouble(Employee::getSalary));
    }

    /**
     * {@code minBy(Comparator)} / {@code maxBy(Comparator)} — the extreme element
     * as an {@link Optional}. The collector forms of {@code Stream.min}/
     * {@code max}, usable as downstreams.
     *
     * @return name of the highest-paid employee
     */
    public static Optional<Employee> maxBy() {
        return EMPLOYEES.stream()
                .collect(Collectors.maxBy(java.util.Comparator.comparingDouble(Employee::getSalary)));
    }

    /**
     * {@code reducing(op)} — collector form of {@code reduce(BinaryOperator)};
     * returns an {@link Optional}.
     *
     * @return longest name
     */
    public static Optional<String> reducingNoIdentity() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(Collectors.reducing((a, b) -> a.length() >= b.length() ? a : b));
    }

    /**
     * {@code reducing(identity, op)} — collector form with an identity; returns a
     * value, not an {@code Optional}.
     *
     * @return concatenated initials
     */
    public static String reducingWithIdentity() {
        return EMPLOYEES.stream()
                .map(e -> e.getName().substring(0, 1))
                .collect(Collectors.reducing("", String::concat));
    }

    /**
     * {@code reducing(identity, mapper, op)} — map each element then reduce; the
     * three-arg form, most valuable as a downstream collector. Here: max salary
     * per the whole stream, expressed as a reducing collector.
     *
     * @return highest salary value
     */
    public static double reducingWithMapper() {
        return EMPLOYEES.stream()
                .collect(Collectors.reducing(0.0, Employee::getSalary, Double::max));
    }

    /** Runs every aggregating demo. */
    public static void main(String[] args) {
        System.out.println("counting:               " + counting());
        System.out.println("summingDouble (salary): " + summingDouble());
        System.out.println("averagingInt (age):     " + averagingInt());
        System.out.println("summarizingDouble:      " + summarizingDouble());
        System.out.println("maxBy (salary):         " + maxBy().map(Employee::getName).orElse("-"));
        System.out.println("reducing (longest name):" + reducingNoIdentity().orElse("-"));
        System.out.println("reducing (initials):    " + reducingWithIdentity());
        System.out.println("reducing (max salary):  " + reducingWithMapper());
    }
}
