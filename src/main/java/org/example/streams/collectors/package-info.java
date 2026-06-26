/**
 * <h1>The {@code Collectors} Toolkit</h1>
 *
 * {@code collect(Collector)} is the most powerful terminal op: a <b>mutable
 * reduction</b> that pours elements into a container. The
 * {@link java.util.stream.Collectors} factory supplies ready-made collectors,
 * grouped here by purpose:
 * <ul>
 *   <li>{@link org.example.streams.collectors.ToCollections} — into List / Set /
 *       Map / custom collections, mutable and unmodifiable</li>
 *   <li>{@link org.example.streams.collectors.Grouping} — {@code groupingBy},
 *       {@code partitioningBy} (multi-level supported)</li>
 *   <li>{@link org.example.streams.collectors.Aggregating} — numeric & reducing:
 *       {@code counting}, {@code summingX}, {@code averagingX},
 *       {@code summarizingX}, {@code minBy}, {@code maxBy}, {@code reducing}</li>
 *   <li>{@link org.example.streams.collectors.Stringy} — {@code joining}</li>
 *   <li>{@link org.example.streams.collectors.Adapting} — collectors that wrap
 *       other collectors: {@code mapping}, {@code filtering}, {@code flatMapping},
 *       {@code collectingAndThen}, {@code teeing}</li>
 * </ul>
 *
 * <h2>Downstream collectors</h2>
 * Many collectors accept a second "downstream" collector applied to each group.
 * That composition is the key to expressing complex aggregations declaratively,
 * e.g. {@code groupingBy(dept, averagingDouble(salary))}.
 */
package org.example.streams.collectors;
