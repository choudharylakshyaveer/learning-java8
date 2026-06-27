package org.example.java21;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * <b>Virtual Threads</b> (JEP 444, final in Java 21).
 * <p>
 * A virtual thread is a lightweight thread scheduled by the JVM onto a small
 * pool of OS ("platform") threads. They are so cheap you can have millions at
 * once, which makes the simple <i>thread-per-task</i> blocking style scale like
 * async code - without the callback/reactive complexity.
 *
 * <h2>Key ideas</h2>
 * <ul>
 *   <li>A virtual thread that <b>blocks</b> (I/O, sleep, lock) is unmounted from
 *       its carrier OS thread, freeing it for other virtual threads.</li>
 *   <li>Create one with {@code Thread.ofVirtual()} or run a whole task pool with
 *       {@code Executors.newVirtualThreadPerTaskExecutor()}.</li>
 *   <li>They are daemon-like, always non-pooled (one per task) - never pool
 *       virtual threads; just create one per task.</li>
 *   <li>Pinning caveat: a virtual thread inside a {@code synchronized} block
 *       cannot unmount; prefer {@link java.util.concurrent.locks.ReentrantLock}
 *       for long blocking sections.</li>
 * </ul>
 */
public class VirtualThreads {

    /**
     * Create and run a single virtual thread directly. {@code Thread.ofVirtual()}
     * returns a builder; {@code start(Runnable)} launches it. {@code join} waits.
     *
     * @return whether the thread reported itself virtual
     * @throws InterruptedException if joining is interrupted
     */
    public static boolean singleVirtualThread() throws InterruptedException {
        var result = new boolean[1];
        Thread vt = Thread.ofVirtual()
                .name("demo-vt")
                .start(() -> result[0] = Thread.currentThread().isVirtual());
        vt.join();
        return result[0];
    }

    /**
     * Launch 10,000 virtual threads, each "blocking" on a short sleep. With
     * platform threads this would exhaust memory; with virtual threads it is
     * trivial. The {@code try-with-resources} on the executor blocks until every
     * task finishes (close = shutdown + await).
     *
     * @return number of tasks that completed
     */
    public static int manyVirtualThreads() {
        AtomicInteger done = new AtomicInteger();
        try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 10_000).forEach(i ->
                    exec.submit(() -> {
                        try {
                            Thread.sleep(Duration.ofMillis(10)); // unmounts the carrier
                            done.incrementAndGet();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }));
        } // close() waits for all 10k tasks
        return done.get();
    }

    /**
     * Use the executor to fan out tasks that return values, then gather results.
     * Demonstrates {@code submit(Callable)} → {@link Future} with virtual threads.
     *
     * @return sum of squares 1..100 computed across 100 virtual threads
     * @throws Exception if any task fails
     */
    public static int fanOutAndCollect() throws Exception {
        try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<Integer>> tasks = IntStream.rangeClosed(1, 100)
                    .<Callable<Integer>>mapToObj(n -> () -> n * n)
                    .toList();
            List<Future<Integer>> futures = exec.invokeAll(tasks);
            int sum = 0;
            for (Future<Integer> f : futures) sum += f.get();
            return sum;
        }
    }

    /**
     * Contrast platform vs virtual at the API level: both are {@link Thread},
     * but {@code isVirtual()} differs and creation cost is wildly different.
     *
     * @return "platform=false virtual=true" style flags
     * @throws InterruptedException if joining is interrupted
     */
    public static String platformVsVirtual() throws InterruptedException {
        Thread platform = Thread.ofPlatform().unstarted(() -> {});
        Thread virtual = Thread.ofVirtual().unstarted(() -> {});
        return "platform.isVirtual=" + platform.isVirtual()
                + " virtual.isVirtual=" + virtual.isVirtual();
    }

    /** Runs every virtual-thread demo. */
    public static void main(String[] args) throws Exception {
        System.out.println("single virtual thread isVirtual: " + singleVirtualThread());
        System.out.println("10,000 virtual threads done:     " + manyVirtualThreads());
        System.out.println("fan-out sum of squares 1..100:   " + fanOutAndCollect());
        System.out.println("platform vs virtual:             " + platformVsVirtual());
    }
}
