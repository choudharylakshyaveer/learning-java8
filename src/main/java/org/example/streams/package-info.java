/**
 * <h1>Java Stream API — Learning Tutorial</h1>
 *
 * A guided, example-driven tour of {@link java.util.stream.Stream} and friends.
 * Every public method here demonstrates exactly one Stream API operation, with
 * Javadoc that explains <i>what</i> it does, <i>when</i> it runs, and the common
 * gotchas. All examples are backed by the seeded employee data in
 * {@link org.example.dao.data.EmployeeData} so results are concrete and stable.
 *
 * <h2>Mental model</h2>
 * A stream pipeline has three parts:
 * <pre>
 *   source  ──▶  0..n intermediate ops  ──▶  1 terminal op
 *   (list)        (filter, map, ...)          (collect, forEach, ...)
 * </pre>
 *
 * <h2>Key rules</h2>
 * <ul>
 *   <li><b>Lazy:</b> intermediate ops do nothing until a terminal op runs.</li>
 *   <li><b>Single-use:</b> a stream is consumed by its terminal op; reusing it
 *       throws {@link java.lang.IllegalStateException}.</li>
 *   <li><b>Stateless vs stateful:</b> {@code map}/{@code filter} need no memory;
 *       {@code sorted}/{@code distinct}/{@code limit} buffer or remember state.</li>
 *   <li><b>Short-circuiting:</b> {@code findFirst}, {@code anyMatch}, {@code limit}
 *       can finish before consuming the whole source.</li>
 *   <li><b>Non-interfering:</b> don't mutate the source during a pipeline.</li>
 * </ul>
 *
 * <h2>Package map</h2>
 * <ul>
 *   <li>{@link org.example.streams.creation}     — making streams</li>
 *   <li>{@link org.example.streams.intermediate} — filter / map / sort / etc.</li>
 *   <li>{@link org.example.streams.terminal}     — collect / reduce / match / etc.</li>
 *   <li>{@link org.example.streams.collectors}   — the {@code Collectors} toolkit</li>
 *   <li>{@link org.example.streams.problems}     — applied practice problems</li>
 * </ul>
 *
 * Version markers in Javadoc ({@code @since 9}, etc.) note operations added after
 * Java 8. They compile here because the project builds on a modern JDK.
 */
package org.example.streams;
