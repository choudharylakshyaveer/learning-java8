package org.example.streams.intermediate;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Intermediate operations that <b>select or trim</b> elements without changing
 * their type: {@code filter}, {@code distinct}, {@code limit}, {@code skip},
 * {@code takeWhile}, {@code dropWhile}.
 * <p>
 * None of these can increase the element count — at most they keep what is
 * already there.
 */
public class Filtering {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code filter(Predicate)} — keep elements for which the predicate is true.
     * Stateless and lazy. The canonical way to narrow a stream.
     *
     * @return employees in the IT department
     */
    public static List<String> filter() {
        return EMPLOYEES.stream()
                .filter(e -> e.getDepartName().equals("IT"))
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    /**
     * {@code distinct()} — drop duplicates, compared via {@code equals}/
     * {@code hashCode}. Stateful: it tracks elements already emitted. For
     * objects, ensure {@code equals} is meaningful (here we distinct on the
     * mapped {@code String} department, which is safe).
     *
     * @return each department once, in first-seen order
     */
    public static List<String> distinct() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * {@code limit(maxSize)} — keep only the first {@code maxSize} elements, then
     * stop. <b>Short-circuiting</b>: on a large or infinite source it avoids
     * processing the rest. Stateful.
     *
     * @return first 4 names
     */
    public static List<String> limit() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .limit(4)
                .collect(Collectors.toList());
    }

    /**
     * {@code skip(n)} — discard the first {@code n} elements and keep the rest.
     * The complement of {@code limit}. Combine the two for paging:
     * {@code skip(page*size).limit(size)}.
     *
     * @return names after skipping the first 4
     */
    public static List<String> skip() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .skip(4)
                .collect(Collectors.toList());
    }

    /**
     * {@code takeWhile(Predicate)} — take leading elements <b>while</b> the
     * predicate holds, then stop at the first failure (even if later elements
     * would match). Order-sensitive; pairs naturally with a sorted stream.
     * <p>
     * Here, on salaries sorted ascending, it grabs the cheapest run below 25000.
     *
     * @return salaries taken while &lt; 25000 from a sorted-ascending stream
     * @since 9
     */
    public static List<Double> takeWhile() {
        return EMPLOYEES.stream()
                .map(Employee::getSalary)
                .sorted()
                .takeWhile(s -> s < 25000)
                .collect(Collectors.toList());
    }

    /**
     * {@code dropWhile(Predicate)} — mirror image of {@code takeWhile}: drop the
     * leading run that matches, then keep <b>everything</b> from the first
     * non-match onward.
     *
     * @return salaries remaining after dropping the leading run &lt; 25000
     * @since 9
     */
    public static List<Double> dropWhile() {
        return EMPLOYEES.stream()
                .map(Employee::getSalary)
                .sorted()
                .dropWhile(s -> s < 25000)
                .collect(Collectors.toList());
    }

    /** Runs every filtering demo. */
    public static void main(String[] args) {
        System.out.println("filter (IT):       " + filter());
        System.out.println("distinct (depts):  " + distinct());
        System.out.println("limit (4):         " + limit());
        System.out.println("skip (4):          " + skip());
        System.out.println("takeWhile (<25k):  " + takeWhile());
        System.out.println("dropWhile (<25k):  " + dropWhile());
    }
}
