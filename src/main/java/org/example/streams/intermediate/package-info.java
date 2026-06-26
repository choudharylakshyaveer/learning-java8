/**
 * <h1>Intermediate Operations</h1>
 *
 * Intermediate ops transform one stream into another and are <b>lazy</b> — none
 * of them run until a terminal op pulls elements through. They split into three
 * demo classes by intent:
 * <ul>
 *   <li>{@link org.example.streams.intermediate.Filtering} — choose / trim
 *       elements: {@code filter}, {@code distinct}, {@code limit}, {@code skip},
 *       {@code takeWhile}, {@code dropWhile}</li>
 *   <li>{@link org.example.streams.intermediate.Mapping} — transform / reshape:
 *       {@code map}, {@code mapToInt}, {@code mapToObj}, {@code flatMap},
 *       {@code boxed}, {@code asLongStream}, {@code asDoubleStream}</li>
 *   <li>{@link org.example.streams.intermediate.Ordering} — order / observe:
 *       {@code sorted}, {@code peek}</li>
 * </ul>
 *
 * <h2>Stateless vs stateful</h2>
 * {@code filter}, {@code map}, {@code peek} are <b>stateless</b>: each element is
 * handled independently. {@code distinct}, {@code sorted}, {@code limit},
 * {@code skip} are <b>stateful</b>: they must remember or buffer elements, which
 * matters for performance and for infinite streams.
 */
package org.example.streams.intermediate;
