package org.example.functional;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.Optional;

/**
 * Every {@link Optional} operation. {@code Optional<T>} is a container for
 * "a value or nothing", designed to make absence explicit in the type system
 * and to end defensive {@code null} checks — especially as the return of stream
 * terminals like {@code findFirst}, {@code min}, {@code reduce}.
 *
 * <h2>Creating</h2>
 * {@code of} (value must be non-null), {@code ofNullable} (null → empty),
 * {@code empty}.
 * <h2>Inspecting / transforming</h2>
 * {@code isPresent}, {@code isEmpty}, {@code ifPresent}, {@code ifPresentOrElse},
 * {@code map}, {@code flatMap}, {@code filter}.
 * <h2>Extracting</h2>
 * {@code orElse}, {@code orElseGet}, {@code orElseThrow}, {@code or}, {@code get}.
 */
public class OptionalDemo {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code of} / {@code ofNullable} / {@code empty} — the three constructors.
     * {@code of(null)} throws; {@code ofNullable(null)} yields empty safely.
     *
     * @return "of=.. ofNullable=.. empty=.." present-states
     */
    public static String creating() {
        Optional<String> of = Optional.of("value");
        Optional<String> ofNullable = Optional.ofNullable(null);
        Optional<String> empty = Optional.empty();
        return "of=" + of.isPresent() + " ofNullable=" + ofNullable.isPresent()
                + " empty=" + empty.isPresent();
    }

    /**
     * {@code map(Function)} — transform the contained value if present, else stay
     * empty. No null check needed; chaining is safe.
     *
     * @return upper-cased name of the first IT employee, or "NONE"
     */
    public static String mapping() {
        return EMPLOYEES.stream()
                .filter(e -> e.getDepartName().equals("IT"))
                .findFirst()
                .map(Employee::getName)      // Optional<Employee> -> Optional<String>
                .map(String::toUpperCase)    // chain another transform
                .orElse("NONE");
    }

    /**
     * {@code flatMap(Function)} — like {@code map} but the mapper itself returns
     * an {@code Optional}; flattens {@code Optional<Optional<T>>} to
     * {@code Optional<T>}. Use when the transform is already optional-returning.
     *
     * @return first manager-of-IT lookup result, or "no chain"
     */
    public static String flatMapping() {
        Optional<Employee> first = EMPLOYEES.stream().findFirst();
        // a mapper that itself returns Optional -> flatMap avoids nesting
        return first.flatMap(OptionalDemo::departmentInitial).orElse("no chain");
    }

    /** Helper returning an Optional, to demonstrate {@code flatMap}. */
    private static Optional<String> departmentInitial(Employee e) {
        String dep = e.getDepartName();
        return dep.isEmpty() ? Optional.empty() : Optional.of(dep.substring(0, 1));
    }

    /**
     * {@code filter(Predicate)} — keep the value only if it matches, else become
     * empty.
     *
     * @return present only if the first employee earns over 100000 (it won't)
     */
    public static boolean filtering() {
        return EMPLOYEES.stream().findFirst()
                .filter(e -> e.getSalary() > 100000)
                .isPresent();
    }

    /**
     * The extraction family:
     * <ul>
     *   <li>{@code orElse(default)} — eagerly-evaluated fallback.</li>
     *   <li>{@code orElseGet(Supplier)} — lazily-evaluated fallback (use when the
     *       default is expensive).</li>
     *   <li>{@code orElseThrow(Supplier)} — throw if empty.</li>
     * </ul>
     *
     * @return "orElse=.. orElseGet=.." for an empty Optional
     */
    public static String extracting() {
        Optional<String> empty = Optional.empty();
        String a = empty.orElse("fallback");
        String b = empty.orElseGet(() -> "lazy-fallback");
        return "orElse=" + a + " orElseGet=" + b;
    }

    /**
     * {@code orElseThrow(Supplier)} — convert absence into an exception. Shown
     * on a present Optional (no throw) and described for the empty case.
     *
     * @return the value, since it is present
     */
    public static String orElseThrow() {
        return Optional.of("here")
                .orElseThrow(() -> new IllegalStateException("would throw if empty"));
    }

    /**
     * {@code ifPresent(Consumer)} and {@code ifPresentOrElse(action, empty)} —
     * run side effects for the present / absent cases without unwrapping.
     *
     * @return log text produced by the two branches
     */
    public static String ifPresent() {
        StringBuilder log = new StringBuilder();
        Optional.of("X").ifPresent(v -> log.append("present:").append(v).append(" "));
        Optional.empty().ifPresentOrElse(
                v -> log.append("got:").append(v),
                () -> log.append("was-empty"));
        return log.toString();
    }

    /**
     * {@code or(Supplier)} — supply an alternative {@code Optional} when empty,
     * keeping the result optional (unlike {@code orElse}, which unwraps).
     *
     * @return value from the fallback Optional
     */
    public static String orChain() {
        return Optional.<String>empty()
                .or(() -> Optional.of("backup"))
                .get();
    }

    /** Runs every Optional demo. */
    public static void main(String[] args) {
        System.out.println("creating:       " + creating());
        System.out.println("map:            " + mapping());
        System.out.println("flatMap:        " + flatMapping());
        System.out.println("filter:         " + filtering());
        System.out.println("orElse/orElseGet:" + extracting());
        System.out.println("orElseThrow:    " + orElseThrow());
        System.out.println("ifPresent:      " + ifPresent());
        System.out.println("or:             " + orChain());
    }
}
