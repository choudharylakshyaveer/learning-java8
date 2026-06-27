package org.example.streams.terminal;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * The <b>three-argument</b> {@code collect(supplier, accumulator, combiner)}
 * terminal — the low-level mutable-reduction form that underlies every
 * {@link java.util.stream.Collectors} factory.
 * <p>
 * Whereas {@code collect(Collector)} hands you a pre-packaged recipe, this
 * overload lets you spell out the reduction yourself with three functions:
 * <ol>
 *   <li><b>supplier</b> — creates a fresh mutable result container
 *       (e.g. {@code ArrayList::new}); called once per thread.</li>
 *   <li><b>accumulator</b> — folds one element into a container
 *       ({@code List::add}).</li>
 *   <li><b>combiner</b> — merges two containers into one
 *       ({@code List::addAll}); only used for parallel streams, where each
 *       thread builds a partial container.</li>
 * </ol>
 * Use it when no built-in {@code Collector} fits; otherwise prefer
 * {@code Collectors} for readability.
 */
public class MutableCollect {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * Reproduce {@code Collectors.toList()} by hand with the 3-arg collect.
     * supplier = new list, accumulator = add element, combiner = addAll.
     *
     * @return employee names, collected into an {@link ArrayList} manually
     */
    public static List<String> manualToList() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(
                        ArrayList::new,   // supplier:    new container
                        List::add,        // accumulator: fold one element in
                        List::addAll);    // combiner:    merge partials (parallel)
    }

    /**
     * Build a {@link StringBuilder} of comma-joined names via 3-arg collect.
     * Shows a container type ({@code StringBuilder}) that is not a collection;
     * the combiner appends one builder onto another.
     *
     * @return names joined into a single StringBuilder's text
     */
    public static String manualStringBuilder() {
        StringBuilder sb = EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(
                        StringBuilder::new,
                        (b, name) -> {
                            if (b.length() > 0) b.append(", ");
                            b.append(name);
                        },
                        (b1, b2) -> {
                            if (b1.length() > 0 && b2.length() > 0) b1.append(", ");
                            b1.append(b2);
                        });
        return sb.toString();
    }

    /**
     * Collect distinct departments into a {@link TreeSet} (sorted, unique) with
     * the 3-arg form — supplier picks the concrete container type.
     *
     * @return sorted unique department names
     */
    public static TreeSet<String> manualTreeSet() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .collect(TreeSet::new, TreeSet::add, TreeSet::addAll);
    }

    /** Runs every 3-arg collect demo. */
    public static void main(String[] args) {
        System.out.println("manual toList:        " + manualToList());
        System.out.println("manual StringBuilder: " + manualStringBuilder());
        System.out.println("manual TreeSet:       " + manualTreeSet());
    }
}
