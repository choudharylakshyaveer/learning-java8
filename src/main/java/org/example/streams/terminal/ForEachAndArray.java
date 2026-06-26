package org.example.streams.terminal;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Terminal operations that <b>consume</b> the stream for side effects or
 * <b>export</b> it to another container:
 * {@code forEach}, {@code forEachOrdered}, {@code toArray}, {@code toList}.
 */
public class ForEachAndArray {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code forEach(Consumer)} — run an action per element for its side effect.
     * <b>No ordering guarantee</b> on a parallel stream. Returns {@code void};
     * prefer {@code collect}/{@code map} when you need a result.
     */
    public static void forEach() {
        EMPLOYEES.stream()
                .filter(e -> e.getAge() < 28)
                .forEach(e -> System.out.println("  young: " + e.getName()));
    }

    /**
     * {@code forEachOrdered(Consumer)} — same as {@code forEach} but always
     * follows encounter order, even in parallel (at a synchronisation cost).
     */
    public static void forEachOrdered() {
        EMPLOYEES.parallelStream()
                .map(Employee::getName)
                .forEachOrdered(n -> System.out.print(n + " "));
        System.out.println();
    }

    /**
     * {@code toArray()} — returns an {@code Object[]}. Loses the element type.
     *
     * @return employee count via the untyped array's length
     */
    public static int toArrayObject() {
        Object[] arr = EMPLOYEES.stream().toArray();
        return arr.length;
    }

    /**
     * {@code toArray(IntFunction)} — the typed form: pass a generator
     * ({@code String[]::new}) to get a correctly-typed array back.
     *
     * @return names as a {@code String[]}
     */
    public static String[] toArrayTyped() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .toArray(String[]::new);
    }

    /**
     * {@code toList()} — returns an <b>unmodifiable</b> {@code List} in one call.
     * Shorter than {@code collect(Collectors.toList())}, and the result rejects
     * mutation (unlike {@code Collectors.toList()}, whose mutability is
     * unspecified).
     *
     * @return department names as an unmodifiable list
     * @since 16
     */
    public static List<String> toList() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .distinct()
                .toList();
    }

    /** Runs every consume/export demo. */
    public static void main(String[] args) {
        System.out.println("forEach (age<28):");
        forEach();
        System.out.print("forEachOrdered: ");
        forEachOrdered();
        System.out.println("toArray (Object[] len): " + toArrayObject());
        System.out.println("toArray (typed):        " + Arrays.toString(toArrayTyped()));
        System.out.println("toList (unmodifiable):  " + toList());
        // Demonstrate immutability of toList():
        try {
            toList().add("X");
        } catch (UnsupportedOperationException ex) {
            System.out.println("  -> toList() result is unmodifiable (add() threw)");
        }
    }
}
