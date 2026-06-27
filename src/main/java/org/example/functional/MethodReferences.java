package org.example.functional;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * The <b>four kinds of method reference</b>. A method reference is just a
 * compact lambda whose body is a single method call; the compiler infers the
 * target functional interface.
 *
 * <table border="1">
 *   <caption>Method-reference forms</caption>
 *   <tr><th>Kind</th><th>Syntax</th><th>Equivalent lambda</th></tr>
 *   <tr><td>1. Static</td>
 *       <td>{@code Integer::parseInt}</td><td>{@code s -> Integer.parseInt(s)}</td></tr>
 *   <tr><td>2. Bound instance</td>
 *       <td>{@code obj::method}</td><td>{@code x -> obj.method(x)}</td></tr>
 *   <tr><td>3. Unbound instance</td>
 *       <td>{@code String::toUpperCase}</td><td>{@code s -> s.toUpperCase()}</td></tr>
 *   <tr><td>4. Constructor</td>
 *       <td>{@code ArrayList::new}</td><td>{@code () -> new ArrayList<>()}</td></tr>
 * </table>
 */
public class MethodReferences {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * Kind 1 — <b>static</b> method reference: {@code Integer::parseInt} stands
     * in for a {@code Function<String,Integer>}.
     *
     * @return parsed integers
     */
    public static List<Integer> staticRef() {
        return java.util.stream.Stream.of("10", "20", "30")
                .map(Integer::parseInt)   // s -> Integer.parseInt(s)
                .collect(Collectors.toList());
    }

    /**
     * Kind 2 — <b>bound</b> instance reference: bound to a <i>specific</i>
     * object ({@code prefix} here). The receiver is fixed; the lambda argument
     * becomes the method argument.
     *
     * @return whether each name starts with "J", via a bound reference
     */
    public static List<Boolean> boundRef() {
        String prefix = "J";
        // prefix is the fixed receiver; e.getName() is passed as the argument...
        // actually we bind to the name string per-call below to show the form:
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .map(prefix::equals)      // name -> prefix.equals(name)  (bound to 'prefix')
                .collect(Collectors.toList());
    }

    /**
     * Kind 3 — <b>unbound</b> instance reference: {@code Employee::getName} is a
     * {@code Function<Employee,String>}. The receiver is supplied later as the
     * first lambda argument ({@code e -> e.getName()}). This is the form most
     * used in streams.
     *
     * @return employee names
     */
    public static List<String> unboundRef() {
        return EMPLOYEES.stream()
                .map(Employee::getName)   // e -> e.getName()
                .collect(Collectors.toList());
    }

    /**
     * Kind 4 — <b>constructor</b> reference: {@code StringBuilder::new} is a
     * {@code Supplier<StringBuilder>}; with an argument it becomes a
     * {@code Function}/{@code BiFunction} matching the chosen constructor.
     *
     * @return "supplier=.. function=.." built via constructor references
     */
    public static String constructorRef() {
        Supplier<StringBuilder> empty = StringBuilder::new;          // () -> new StringBuilder()
        Function<String, StringBuilder> fromStr = StringBuilder::new; // s -> new StringBuilder(s)
        BiFunction<char[], Integer, String> mkString =
                (chars, len) -> new String(chars, 0, len);           // (constructor-like) demo
        String s = mkString.apply(new char[]{'h', 'i', '!'}, 2);
        return "supplier=[" + empty.get() + "] function=[" + fromStr.apply("seed") + "] str=" + s;
    }

    /** Runs every method-reference demo. */
    public static void main(String[] args) {
        System.out.println("1 static:      " + staticRef());
        System.out.println("2 bound:       " + boundRef());
        System.out.println("3 unbound:     " + unboundRef());
        System.out.println("4 constructor: " + constructorRef());
    }
}
