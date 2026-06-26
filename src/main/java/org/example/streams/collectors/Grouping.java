package org.example.streams.collectors;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/**
 * Grouping collectors: {@code groupingBy} (three overloads) and
 * {@code partitioningBy} (two overloads).
 * <p>
 * {@code groupingBy} buckets elements by an arbitrary key into a
 * {@code Map<K, ...>}. {@code partitioningBy} is the special case of a boolean
 * key, always producing exactly two buckets ({@code true} / {@code false}),
 * even when one is empty.
 *
 * <h2>One generic form to rule them all</h2>
 * The three {@code groupingBy} overloads are not three different operations -
 * the 1-arg and 2-arg forms are just the 3-arg form
 * {@code groupingBy(classifier, mapFactory, downstream)} with defaults filled
 * in ({@code HashMap::new} and {@code toList()}). {@link #groupBy} below exposes
 * that single general form, so you never need to remember which overload to
 * reach for - always call {@code groupBy} and pass the map type and downstream
 * you actually want.
 */
public class Grouping {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    // ----------------------------------------------------------------------
    // THE ONE GENERIC METHOD
    // ----------------------------------------------------------------------

    /**
     * A single, fully general grouping helper that subsumes <b>every</b>
     * {@code Collectors.groupingBy} variant. It mirrors the most general JDK
     * overload {@code groupingBy(classifier, mapFactory, downstream)} exactly:
     * <ul>
     *   <li>Want the plain {@code Map<K, List<T>>} (1-arg form)? pass
     *       {@code HashMap::new} and {@code Collectors.toList()}.</li>
     *   <li>Want a downstream aggregation (2-arg form)? pass {@code HashMap::new}
     *       and your downstream.</li>
     *   <li>Want a specific map type and downstream (3-arg form)? pass both.</li>
     *   <li>Want multi-level grouping? pass another {@code groupingBy} as the
     *       downstream.</li>
     * </ul>
     * Because the map factory and downstream are parameters, this one method
     * covers all cases without you choosing an overload.
     *
     * @param source     the elements to group
     * @param classifier maps each element to its group key
     * @param mapFactory supplies the result map (e.g. {@code HashMap::new},
     *                   {@code TreeMap::new}, {@code LinkedHashMap::new})
     * @param downstream collector applied to the elements of each group
     * @param <T>        element type
     * @param <K>        group-key type
     * @param <D>        per-group result type produced by the downstream
     * @param <M>        result map type
     * @return the grouped map produced by {@code mapFactory}
     */
    public static <T, K, D, M extends Map<K, D>> M groupBy(
            Collection<T> source,
            Function<? super T, ? extends K> classifier,
            Supplier<M> mapFactory,
            Collector<? super T, ?, D> downstream) {
        return source.stream()
                .collect(Collectors.groupingBy(classifier, mapFactory, downstream));
    }

    // ----------------------------------------------------------------------
    // The same results, expressed through the ONE generic groupBy.
    // Every method below calls the single 4-arg groupBy directly, passing the
    // map factory explicitly (HashMap::new for the default cases).
    // ----------------------------------------------------------------------

    /** Plain grouping (JDK 1-arg form) via {@code groupBy} + {@code toList()}. */
    public static Map<String, List<Employee>> plain() {
        return groupBy(EMPLOYEES, Employee::getDepartName, HashMap::new, Collectors.toList());
    }

    /** Downstream aggregation (JDK 2-arg form): headcount per department. */
    public static Map<String, Long> headcount() {
        return groupBy(EMPLOYEES, Employee::getDepartName, HashMap::new, Collectors.counting());
    }

    /** Custom map type (JDK 3-arg form): sorted department to average salary. */
    public static Map<String, Double> avgSalarySorted() {
        return groupBy(EMPLOYEES, Employee::getDepartName, TreeMap::new,
                Collectors.averagingDouble(Employee::getSalary));
    }

    /** Multi-level grouping: department to gender to count, all via {@code groupBy}. */
    public static Map<String, Map<String, Long>> deptThenGender() {
        return groupBy(EMPLOYEES, Employee::getDepartName, HashMap::new,
                Collectors.groupingBy(Employee::getGender, Collectors.counting()));
    }

    // ----------------------------------------------------------------------
    // partitioningBy stays separate: its key is Boolean, and it guarantees
    // BOTH true/false buckets exist (groupingBy omits empty groups), so it is
    // not reducible to groupingBy.
    // ----------------------------------------------------------------------

    /**
     * {@code partitioningBy(predicate, downstream)} - kept separate on purpose:
     * unlike {@code groupingBy(Boolean key)}, it always yields both {@code true}
     * and {@code false} entries even when one side is empty.
     *
     * @return partition to names, split by salary &ge; 30000
     */
    public static Map<Boolean, List<String>> partition() {
        return EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(
                        e -> e.getSalary() >= 30000,
                        Collectors.mapping(Employee::getName, Collectors.toList())));
    }

    /** Runs every grouping demo through the single generic helper. */
    public static void main(String[] args) {
        System.out.println("groupBy plain:        " + plain().keySet());
        System.out.println("groupBy headcount:    " + headcount());
        System.out.println("groupBy avg (sorted): " + avgSalarySorted());
        System.out.println("groupBy multi-level:  " + deptThenGender());
        System.out.println("partitioningBy:       " + partition());
    }
}
