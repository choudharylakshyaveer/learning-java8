package org.example.streams.terminal;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Terminal operations available <b>only on primitive streams</b>
 * ({@link java.util.stream.IntStream}, {@code LongStream}, {@code DoubleStream}):
 * {@code sum}, {@code average}, {@code min}, {@code max}, and the all-in-one
 * {@code summaryStatistics}.
 * <p>
 * Reach a primitive stream with {@code mapToInt}/{@code mapToLong}/
 * {@code mapToDouble}. These terminals avoid boxing and are the idiomatic way to
 * do arithmetic over a stream.
 */
public class NumericTerminals {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code sum()} — total of all values. Returns a primitive (here
     * {@code int}); an empty stream sums to {@code 0}.
     *
     * @return combined age
     */
    public static int sum() {
        return EMPLOYEES.stream().mapToInt(Employee::getAge).sum();
    }

    /**
     * {@code average()} — arithmetic mean as an {@link OptionalDouble}; empty
     * when there are no elements (so it cannot silently return a misleading 0).
     *
     * @return mean age, or 0 if none
     */
    public static double average() {
        OptionalDouble avg = EMPLOYEES.stream().mapToInt(Employee::getAge).average();
        return avg.orElse(0);
    }

    /**
     * {@code min()} / {@code max()} on a primitive stream — return
     * {@link OptionalInt} (no comparator needed; natural numeric order is used).
     *
     * @return "min=.. max=.." ages
     */
    public static String minMax() {
        OptionalInt min = EMPLOYEES.stream().mapToInt(Employee::getAge).min();
        OptionalInt max = EMPLOYEES.stream().mapToInt(Employee::getAge).max();
        return "min=" + min.orElse(-1) + " max=" + max.orElse(-1);
    }

    /**
     * {@code summaryStatistics()} — computes count, sum, min, max, and average in
     * a <b>single pass</b>, returning an {@link IntSummaryStatistics}. Preferred
     * when you need several of these numbers at once.
     *
     * @return age statistics
     */
    public static IntSummaryStatistics summaryStatistics() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .summaryStatistics();
    }

    /** Runs every numeric-terminal demo. */
    public static void main(String[] args) {
        System.out.println("sum (ages):        " + sum());
        System.out.println("average (age):     " + average());
        System.out.println("min/max (age):     " + minMax());
        System.out.println("summaryStatistics: " + summaryStatistics());
    }
}
