/**
 * <h1>Primitive Streams</h1>
 *
 * {@link java.util.stream.IntStream}, {@link java.util.stream.LongStream}, and
 * {@link java.util.stream.DoubleStream} are specialised streams of primitives.
 * They exist to <b>avoid boxing</b> and to offer numeric terminals that
 * {@code Stream<T>} lacks: {@code sum}, {@code average}, {@code min}, {@code max},
 * {@code summaryStatistics}.
 *
 * <h2>Getting in and out</h2>
 * <ul>
 *   <li>Object → primitive: {@code mapToInt}, {@code mapToLong},
 *       {@code mapToDouble}.</li>
 *   <li>Primitive → object: {@code boxed}, {@code mapToObj}.</li>
 *   <li>Widen: {@code asLongStream}, {@code asDoubleStream}.</li>
 *   <li>Sources: {@code IntStream.of}, {@code range}, {@code rangeClosed},
 *       {@code iterate}, {@code generate}.</li>
 * </ul>
 *
 * @see org.example.streams.primitive.PrimitiveStreams
 */
package org.example.streams.primitive;
