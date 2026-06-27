/**
 * <h1>Parallel Streams</h1>
 *
 * A stream can run its pipeline across multiple threads (the common
 * {@link java.util.concurrent.ForkJoinPool}). Switching is a one-word change —
 * {@code parallelStream()} or {@code .parallel()} — but correctness and speed
 * are <b>not</b> automatic.
 *
 * <h2>Rules for correct parallel results</h2>
 * <ul>
 *   <li><b>Associative</b> reduction: {@code (a op b) op c == a op (b op c)}.
 *       Sum and max are associative; subtraction is not.</li>
 *   <li><b>Stateless, non-interfering</b> lambdas: no shared mutable state, no
 *       mutation of the source.</li>
 *   <li>A correct <b>combiner</b> in {@code reduce}/{@code collect} so partial
 *       results merge properly.</li>
 *   <li>Use <b>concurrent</b> or per-thread containers — never a plain
 *       {@code ArrayList} written from the lambda.</li>
 * </ul>
 *
 * <h2>When parallel actually helps</h2>
 * Large N, CPU-bound per-element work, a cheaply-splittable source
 * ({@code ArrayList}, arrays, {@code IntStream.range}), and no ordering
 * constraint. For small or IO-bound work it is usually slower.
 *
 * @see org.example.streams.parallel.ParallelStreams
 */
package org.example.streams.parallel;
