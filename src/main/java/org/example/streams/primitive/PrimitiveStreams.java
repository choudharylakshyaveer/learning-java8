package org.example.streams.primitive;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Consolidated tour of {@link IntStream}, {@link LongStream}, and
 * {@link DoubleStream}: how to create them, the numeric terminals unique to
 * them, and how to bridge to and from object streams.
 */
public class PrimitiveStreams {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code IntStream.of(...)} — a primitive stream from explicit int values.
     *
     * @return sum of the literal values
     */
    public static int intStreamOf() {
        return IntStream.of(3, 1, 4, 1, 5, 9).sum();
    }

    /**
     * {@code IntStream.range(start, endExclusive)} vs
     * {@code rangeClosed(start, endInclusive)} — the two range factories.
     *
     * @return "range=N rangeClosed=M" element counts for 1..5
     */
    public static String ranges() {
        long open = IntStream.range(1, 5).count();        // 1,2,3,4
        long closed = IntStream.rangeClosed(1, 5).count(); // 1,2,3,4,5
        return "range=" + open + " rangeClosed=" + closed;
    }

    /**
     * The numeric terminals exclusive to primitive streams, all derived from one
     * {@code mapToInt} over the employees' ages.
     *
     * @return "sum/min/max/avg/count" of ages
     */
    public static String numericTerminals() {
        // a Supplier yields a FRESH stream each call (a stream is single-use)
        java.util.function.Supplier<IntStream> ages =
                () -> EMPLOYEES.stream().mapToInt(Employee::getAge);
        int sum = ages.get().sum();
        int min = ages.get().min().orElse(-1);
        int max = ages.get().max().orElse(-1);
        double avg = ages.get().average().orElse(0);
        long count = ages.get().count();
        return "sum=" + sum + " min=" + min + " max=" + max + " avg=" + avg + " count=" + count;
    }

    /**
     * {@code boxed()} — primitive {@code IntStream} → {@code Stream<Integer>} so
     * object collectors apply.
     *
     * @return ages as a boxed list
     */
    public static List<Integer> boxed() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .boxed()
                .collect(Collectors.toList());
    }

    /**
     * {@code mapToObj(IntFunction)} — primitive → arbitrary object stream
     * without first boxing to {@code Integer}.
     *
     * @return age bands built directly from the IntStream
     */
    public static List<String> mapToObj() {
        return EMPLOYEES.stream()
                .mapToInt(Employee::getAge)
                .mapToObj(age -> age < 30 ? "young" : "senior")
                .collect(Collectors.toList());
    }

    /**
     * {@code asLongStream()} / {@code asDoubleStream()} — widen a primitive
     * stream to a wider primitive type without boxing.
     *
     * @return "asLong=.. asDouble=.." sums after widening
     */
    public static String widen() {
        long asLong = IntStream.rangeClosed(1, 5).asLongStream().sum();
        double asDouble = IntStream.rangeClosed(1, 5).asDoubleStream().sum();
        return "asLong=" + asLong + " asDouble=" + asDouble;
    }

    /**
     * Primitive {@code iterate} and {@code generate} — same infinite-source
     * semantics as object streams, but yielding primitives. Both bounded with
     * {@code limit}.
     *
     * @return "iterate=.. generate=.." first elements
     */
    public static String iterateGenerate() {
        List<Integer> it = IntStream.iterate(2, n -> n + 2).limit(4).boxed().collect(Collectors.toList());
        long gen = DoubleStream.generate(() -> 1.0).limit(3).count();
        return "iterate=" + it + " generateCount=" + gen;
    }

    /**
     * {@code summaryStatistics()} on a {@link LongStream} — count/sum/min/max/avg
     * in a single pass; sibling of the Int/Double variants.
     *
     * @return statistics over a long range
     */
    public static String longSummary() {
        var stats = LongStream.rangeClosed(1, 100).summaryStatistics();
        return "count=" + stats.getCount() + " sum=" + stats.getSum()
                + " min=" + stats.getMin() + " max=" + stats.getMax() + " avg=" + stats.getAverage();
    }

    /** Runs every primitive-stream demo. */
    public static void main(String[] args) {
        System.out.println("IntStream.of sum:    " + intStreamOf());
        System.out.println("ranges:              " + ranges());
        System.out.println("numeric terminals:   " + numericTerminals());
        System.out.println("boxed:               " + boxed());
        System.out.println("mapToObj (bands):    " + mapToObj());
        System.out.println("widen:               " + widen());
        System.out.println("iterate/generate:    " + iterateGenerate());
        System.out.println("long summaryStats:   " + longSummary());
    }
}
