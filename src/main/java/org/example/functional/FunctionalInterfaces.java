package org.example.functional;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

/**
 * The built-in functional interfaces in {@code java.util.function}, with their
 * single abstract method (SAM) and the <b>default-method combinators</b> that
 * make them composable.
 *
 * <h2>The core shapes</h2>
 * <table border="1">
 *   <caption>Core functional interfaces</caption>
 *   <tr><th>Interface</th><th>SAM</th><th>Meaning</th></tr>
 *   <tr><td>{@code Function<T,R>}</td>   <td>{@code R apply(T)}</td>     <td>transform T → R</td></tr>
 *   <tr><td>{@code Predicate<T>}</td>    <td>{@code boolean test(T)}</td><td>condition on T</td></tr>
 *   <tr><td>{@code Consumer<T>}</td>     <td>{@code void accept(T)}</td> <td>side-effect on T</td></tr>
 *   <tr><td>{@code Supplier<T>}</td>     <td>{@code T get()}</td>        <td>produce a T</td></tr>
 *   <tr><td>{@code UnaryOperator<T>}</td><td>{@code T apply(T)}</td>     <td>{@code Function<T,T>}</td></tr>
 *   <tr><td>{@code BinaryOperator<T>}</td><td>{@code T apply(T,T)}</td>  <td>{@code BiFunction<T,T,T>}</td></tr>
 * </table>
 * Each also has {@code Bi*} (two-arg) and primitive specialisations
 * ({@code IntFunction}, {@code ToIntFunction}, {@code IntPredicate}, ...) that
 * avoid boxing.
 */
public class FunctionalInterfaces {

    /**
     * {@code Function<T,R>} and its combinators {@code andThen} (apply this,
     * then the next) and {@code compose} (apply the other first). Order is the
     * whole point: {@code f.andThen(g)} = g(f(x)); {@code f.compose(g)} = f(g(x)).
     *
     * @return "andThen=.. compose=.." for x=5 with f=+1, g=*2
     */
    public static String function() {
        Function<Integer, Integer> plusOne = x -> x + 1;
        Function<Integer, Integer> times2 = x -> x * 2;
        int andThen = plusOne.andThen(times2).apply(5);  // (5+1)*2 = 12
        int compose = plusOne.compose(times2).apply(5);  // (5*2)+1 = 11
        return "andThen=" + andThen + " compose=" + compose;
    }

    /**
     * {@code Predicate<T>} and its combinators {@code and}, {@code or},
     * {@code negate} — boolean algebra over conditions, plus the static
     * {@code Predicate.isEqual}.
     *
     * @return "and=.. or=.. negate=.." for value 6 (even? &gt;3?)
     */
    public static String predicate() {
        Predicate<Integer> even = n -> n % 2 == 0;
        Predicate<Integer> gt3 = n -> n > 3;
        boolean and = even.and(gt3).test(6);     // true && true
        boolean or = even.or(gt3).test(1);       // false || false
        boolean negate = even.negate().test(6);  // !true
        return "and=" + and + " or=" + or + " negate=" + negate;
    }

    /**
     * {@code Consumer<T>} and {@code andThen} — chain side effects; both run, in
     * order, on the same input.
     *
     * @return text accumulated by two chained consumers
     */
    public static String consumer() {
        StringBuilder sb = new StringBuilder();
        Consumer<String> first = s -> sb.append("[").append(s);
        Consumer<String> second = s -> sb.append("]");
        first.andThen(second).accept("hi");   // append "[hi" then "]"
        return sb.toString();
    }

    /**
     * {@code Supplier<T>} — a lazy producer that takes no input. The basis of
     * deferred evaluation ({@code orElseGet}, {@code Stream.generate}).
     *
     * @return value produced on demand
     */
    public static String supplier() {
        Supplier<String> lazy = () -> "produced-on-call";
        return lazy.get();
    }

    /**
     * {@code UnaryOperator<T>} ({@code Function<T,T>}) and
     * {@code BinaryOperator<T>} ({@code BiFunction<T,T,T>}) — the
     * same-type specialisations used by {@code map}/{@code reduce}.
     *
     * @return "unary=.. binary=.." for upper-case and concatenation
     */
    public static String operators() {
        UnaryOperator<String> upper = String::toUpperCase;
        BinaryOperator<String> join = (a, b) -> a + "-" + b;
        return "unary=" + upper.apply("hi") + " binary=" + join.apply("a", "b");
    }

    /**
     * {@code BiFunction<T,U,R>} — a two-argument function. {@code BinaryOperator}
     * is the special case where both inputs and the output share one type.
     *
     * @return result of a two-arg function
     */
    public static String biFunction() {
        BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
        return repeat.apply("ab", 3);
    }

    /**
     * Primitive specialisations avoid boxing: {@code ToIntFunction<T>} maps an
     * object to a raw {@code int}; {@code IntBinaryOperator} folds two
     * {@code int}s. These are exactly what {@code mapToInt}/{@code IntStream.reduce}
     * accept.
     *
     * @return "len=.. max=.." using primitive functional interfaces
     */
    public static String primitiveSpecialisations() {
        ToIntFunction<String> length = String::length;
        IntBinaryOperator max = Math::max;
        int len = length.applyAsInt("hello");
        int m = max.applyAsInt(7, 3);
        return "len=" + len + " max=" + m;
    }

    /** Runs every functional-interface demo. */
    public static void main(String[] args) {
        System.out.println("Function:        " + function());
        System.out.println("Predicate:       " + predicate());
        System.out.println("Consumer:        " + consumer());
        System.out.println("Supplier:        " + supplier());
        System.out.println("Unary/Binary:    " + operators());
        System.out.println("BiFunction:      " + biFunction());
        System.out.println("Primitive specs: " + primitiveSpecialisations());
    }
}
