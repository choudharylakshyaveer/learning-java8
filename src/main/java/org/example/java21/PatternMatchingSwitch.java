package org.example.java21;

/**
 * <b>Pattern Matching for {@code switch}</b> (JEP 441, final in Java 21).
 * <p>
 * {@code switch} can now match on the <b>type</b> of a value and bind it to a
 * variable in one step, replacing long {@code if/else instanceof} chains. It
 * supports:
 * <ul>
 *   <li><b>Type patterns</b>: {@code case Integer i ->} binds {@code i}.</li>
 *   <li><b>Guarded patterns</b>: {@code case Integer i when i > 0 ->} adds a
 *       boolean condition with the {@code when} keyword.</li>
 *   <li><b>null handling</b>: a dedicated {@code case null ->} (otherwise a null
 *       selector throws {@link NullPointerException}, as before).</li>
 *   <li><b>Exhaustiveness</b>: over a {@code sealed} type the compiler verifies
 *       all permitted subtypes are handled, so no {@code default} is needed.</li>
 * </ul>
 */
public class PatternMatchingSwitch {

    /**
     * Type patterns + guards + null in a single switch. Note how each
     * {@code case} both tests the type and binds a typed variable usable in the
     * arm; {@code when} refines a case with a boolean guard.
     *
     * @param obj any object (or null)
     * @return a human description chosen by pattern matching
     */
    public static String describe(Object obj) {
        return switch (obj) {
            case null              -> "null reference";
            case Integer i when i < 0 -> "negative int: " + i;     // guarded
            case Integer i         -> "non-negative int: " + i;    // type pattern
            case String s when s.isBlank() -> "blank string";       // guarded
            case String s         -> "string of length " + s.length();
            case int[] arr        -> "int array of " + arr.length;
            default               -> "something else: " + obj.getClass().getSimpleName();
        };
    }

    /** A sealed hierarchy so the switch below can be exhaustive without default. */
    sealed interface Payment permits Cash, Card, Upi {}
    record Cash(double amount) implements Payment {}
    record Card(String number, double amount) implements Payment {}
    record Upi(String vpa, double amount) implements Payment {}

    /**
     * Exhaustive switch over a {@code sealed} interface. Because {@code Payment}
     * permits exactly {@code Cash}, {@code Card}, {@code Upi}, the compiler knows
     * all cases are covered - omit {@code default} and adding a new subtype later
     * becomes a compile error here (a feature, not a bug).
     *
     * @param p the payment
     * @return a processing message
     */
    public static String process(Payment p) {
        return switch (p) {
            case Cash c -> "Cash " + c.amount();
            case Card c -> "Card ****" + c.number().substring(c.number().length() - 4)
                    + " " + c.amount();
            case Upi u  -> "UPI " + u.vpa() + " " + u.amount();
            // no default needed: sealed => exhaustive
        };
    }

    /**
     * Traditional-style {@code switch} as a statement using arrow labels, showing
     * patterns also work in statement form (not only as an expression).
     *
     * @param obj value to classify
     */
    public static void classifyAndPrint(Object obj) {
        switch (obj) {
            case Integer i -> System.out.println("  int -> " + i);
            case String s  -> System.out.println("  str -> " + s);
            default        -> System.out.println("  other -> " + obj);
        }
    }

    /** Runs every pattern-switch demo. */
    public static void main(String[] args) {
        System.out.println("describe(null):   " + describe(null));
        System.out.println("describe(-5):     " + describe(-5));
        System.out.println("describe(42):     " + describe(42));
        System.out.println("describe(\"  \"):   " + describe("  "));
        System.out.println("describe(\"hi\"):   " + describe("hi"));
        System.out.println("describe(int[]):  " + describe(new int[]{1, 2, 3}));

        System.out.println("process(Cash):    " + process(new Cash(500)));
        System.out.println("process(Card):    " + process(new Card("4111111111110042", 1200)));
        System.out.println("process(Upi):     " + process(new Upi("user@bank", 99)));

        System.out.println("statement switch:");
        classifyAndPrint(7);
        classifyAndPrint("seven");
        classifyAndPrint(7.0);
    }
}
