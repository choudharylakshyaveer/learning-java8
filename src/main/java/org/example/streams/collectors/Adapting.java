package org.example.streams.collectors;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Collectors that <b>wrap or combine other collectors</b>:
 * {@code mapping}, {@code filtering}, {@code flatMapping},
 * {@code collectingAndThen}, and {@code teeing}.
 * <p>
 * These rarely stand alone — they adapt a downstream collector, most often
 * inside {@code groupingBy}. They are what make {@code Collectors} composable.
 */
public class Adapting {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code mapping(mapper, downstream)} — transform elements <i>before</i> they
     * reach the downstream collector. Here: group by department, collecting
     * names (not whole employees) into each group.
     *
     * @return department → names
     */
    public static Map<String, List<String>> mapping() {
        return EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartName,
                        Collectors.mapping(Employee::getName, Collectors.toList())));
    }

    /**
     * {@code filtering(predicate, downstream)} — filter <i>within</i> each group.
     * Different from a pre-{@code filter}: empty groups are still kept, because
     * filtering happens after classification.
     *
     * @return department → names of high earners (groups with none stay, empty)
     * @since 9
     */
    public static Map<String, List<String>> filtering() {
        return EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartName,
                        Collectors.filtering(
                                e -> e.getSalary() >= 30000,
                                Collectors.mapping(Employee::getName, Collectors.toList()))));
    }

    /**
     * {@code flatMapping(mapper, downstream)} — like {@code mapping}, but the
     * mapper returns a <i>stream</i> per element, flattened into the group.
     * Here each employee contributes the characters of their name.
     *
     * @return department → distinct letters used in its members' names
     * @since 9
     */
    public static Map<String, java.util.Set<Character>> flatMapping() {
        return EMPLOYEES.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartName,
                        Collectors.flatMapping(
                                e -> e.getName().toLowerCase().chars().mapToObj(c -> (char) c),
                                Collectors.toCollection(java.util.TreeSet::new))));
    }

    /**
     * {@code collectingAndThen(downstream, finisher)} — run a collector, then
     * apply a final transform to its result. Classic use: collect to a list,
     * then wrap it unmodifiable; or collect then extract a single field.
     *
     * @return immutable list of names (finisher wraps it)
     */
    public static List<String> collectingAndThen() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        java.util.Collections::unmodifiableList));
    }

    /**
     * {@code teeing(downstream1, downstream2, merger)} — feed the stream to
     * <b>two</b> collectors at once, then merge their results. One pass, two
     * aggregations. Here: compute count and total salary together, then derive
     * the average.
     *
     * @return average salary, computed via a single teeing pass
     * @since 12
     */
    public static double teeing() {
        return EMPLOYEES.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),                              // branch 1: count
                        Collectors.summingDouble(Employee::getSalary),      // branch 2: sum
                        (count, sum) -> count == 0 ? 0 : sum / count));     // merge -> average
    }

    /** Runs every adapting demo. */
    public static void main(String[] args) {
        System.out.println("mapping:            " + mapping());
        System.out.println("filtering (>=30k):  " + filtering());
        System.out.println("flatMapping:        " + flatMapping());
        System.out.println("collectingAndThen:  " + collectingAndThen());
        System.out.println("teeing (avg salary):" + teeing());
    }
}
