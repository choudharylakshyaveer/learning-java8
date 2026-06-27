package org.example.streams.parallel;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Demonstrates the parallel-execution controls on a stream:
 * {@code parallelStream()}, {@code parallel()}, {@code sequential()},
 * {@code isParallel()}, {@code unordered()} — and the correctness rules that go
 * with them (associativity, combiners, thread-safe accumulation).
 */
public class ParallelStreams {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code Collection.parallelStream()} — open a stream that is parallel from
     * the start, and {@code isParallel()} to confirm the execution mode.
     *
     * @return "parallel=true" plus the (order-independent) salary total
     */
    public static String parallelStream() {
        var stream = EMPLOYEES.parallelStream();
        boolean parallel = stream.isParallel();
        double total = stream.mapToDouble(Employee::getSalary).sum();
        return "parallel=" + parallel + " totalSalary=" + total;
    }

    /**
     * {@code parallel()} / {@code sequential()} — toggle the mode mid-pipeline.
     * The <b>last</b> call wins for the whole pipeline (mode is a property of the
     * pipeline, not of a position in it).
     *
     * @return whether the pipeline ends up sequential after toggling
     */
    public static boolean toggleMode() {
        return EMPLOYEES.stream()
                .parallel()      // request parallel ...
                .sequential()    // ... then back to sequential (this wins)
                .isParallel();
    }

    /**
     * Correct parallel reduction. {@code reduce(identity, accumulator, combiner)}
     * is parallel-safe because the operation (sum of name lengths) is
     * <b>associative</b> and the combiner ({@code Integer::sum}) merges the
     * partial sums each thread computed.
     *
     * @return total length of all names, computed in parallel
     */
    public static int parallelReduce() {
        return EMPLOYEES.parallelStream()
                .reduce(0,
                        (sum, e) -> sum + e.getName().length(), // accumulator (per thread)
                        Integer::sum);                          // combiner (merge threads)
    }

    /**
     * Thread-safe accumulation. When collecting from a parallel stream into a
     * shared container, the container must be concurrency-safe — here a
     * {@link ConcurrentLinkedQueue}. Writing to a plain {@code ArrayList} from a
     * parallel {@code forEach} would be a data race.
     *
     * @return number of names gathered safely in parallel
     */
    public static int threadSafeAccumulation() {
        ConcurrentLinkedQueue<String> safe = new ConcurrentLinkedQueue<>();
        EMPLOYEES.parallelStream()
                .map(Employee::getName)
                .forEach(safe::add);   // safe: queue is concurrent
        return safe.size();
    }

    /**
     * {@code unordered()} — drop the encounter-order constraint so the runtime
     * may parallelise more freely (e.g. {@code limit}/{@code distinct} can skip
     * order bookkeeping). Use only when order genuinely does not matter.
     *
     * @return 5 elements from an unordered parallel stream (which 5 is unspecified)
     */
    public static List<Integer> unordered() {
        return IntStream.rangeClosed(1, 1000)
                .boxed()
                .parallel()
                .unordered()
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * A deliberately <b>wrong</b> reduction to teach associativity. Subtraction
     * is not associative, so a parallel run can give a different answer than a
     * sequential one. We compute both to expose the divergence risk.
     *
     * @return "seq=.. par=.." — values may differ, illustrating the hazard
     */
    public static String nonAssociativePitfall() {
        // (((0-1)-2)-3)... depends on grouping -> unsafe in parallel
        int seq = IntStream.rangeClosed(1, 10).reduce(0, (a, b) -> a - b);
        int par = IntStream.rangeClosed(1, 10).parallel().reduce(0, (a, b) -> a - b);
        return "seq=" + seq + " par=" + par + " (differ => non-associative op is unsafe parallel)";
    }

    /** Runs every parallel-stream demo. */
    public static void main(String[] args) {
        System.out.println("parallelStream:        " + parallelStream());
        System.out.println("toggle (ends seq):     " + toggleMode());
        System.out.println("parallel reduce:       " + parallelReduce());
        System.out.println("thread-safe collect:   " + threadSafeAccumulation() + " names");
        System.out.println("unordered limit 5:     " + unordered());
        System.out.println("non-associative:       " + nonAssociativePitfall());
    }
}
