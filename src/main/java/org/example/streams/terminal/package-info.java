/**
 * <h1>Terminal Operations</h1>
 *
 * A terminal op <b>triggers</b> the lazy pipeline, produces a result or
 * side-effect, and <b>consumes</b> the stream (it cannot be reused). Grouped by
 * intent:
 * <ul>
 *   <li>{@link org.example.streams.terminal.Matching} — boolean / search:
 *       {@code anyMatch}, {@code allMatch}, {@code noneMatch},
 *       {@code findFirst}, {@code findAny}</li>
 *   <li>{@link org.example.streams.terminal.Reduction} — fold to one value:
 *       {@code reduce} (×3), {@code count}, {@code min}, {@code max}</li>
 *   <li>{@link org.example.streams.terminal.ForEachAndArray} — consume / export:
 *       {@code forEach}, {@code forEachOrdered}, {@code toArray}, {@code toList}</li>
 *   <li>{@link org.example.streams.terminal.NumericTerminals} — primitive-stream
 *       numerics: {@code sum}, {@code average}, {@code summaryStatistics}</li>
 * </ul>
 *
 * <h2>Short-circuiting</h2>
 * {@code findFirst}, {@code findAny}, {@code anyMatch}, {@code allMatch},
 * {@code noneMatch} may stop early — they don't always read the whole source.
 * {@code collect} is covered in {@link org.example.streams.collectors}.
 */
package org.example.streams.terminal;
