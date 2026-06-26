package org.example.streams.collectors;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.stream.Collectors;

/**
 * String-building collector: {@code joining} and its three overloads.
 * <p>
 * {@code joining} concatenates {@code CharSequence} elements efficiently using a
 * shared {@link StringBuilder}, far better than {@code reduce(String::concat)},
 * which builds many intermediate strings.
 */
public class Stringy {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code joining()} — concatenate with no delimiter.
     *
     * @return all names run together
     */
    public static String joining() {
        return EMPLOYEES.stream().map(Employee::getName).collect(Collectors.joining());
    }

    /**
     * {@code joining(delimiter)} — concatenate with a separator between elements.
     *
     * @return comma-separated names
     */
    public static String joiningDelimiter() {
        return EMPLOYEES.stream().map(Employee::getName).collect(Collectors.joining(", "));
    }

    /**
     * {@code joining(delimiter, prefix, suffix)} — separator plus wrapping
     * prefix/suffix. Ideal for rendering a literal list or SQL {@code IN (...)}.
     *
     * @return names as a bracketed CSV
     */
    public static String joiningWrapped() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    /** Runs every joining demo. */
    public static void main(String[] args) {
        System.out.println("joining ():        " + joining());
        System.out.println("joining (\", \"):    " + joiningDelimiter());
        System.out.println("joining (wrapped): " + joiningWrapped());
    }
}
