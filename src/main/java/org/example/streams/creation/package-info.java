/**
 * <h1>Creating Streams</h1>
 *
 * Every pipeline starts from a <b>source</b>. This package shows every standard
 * way to obtain a stream:
 * <ul>
 *   <li>From known values — {@code Stream.of}, {@code Stream.empty},
 *       {@code Stream.ofNullable}, {@code Stream.builder}</li>
 *   <li>From arrays / collections — {@code Arrays.stream},
 *       {@code Collection.stream}</li>
 *   <li>Generated / infinite — {@code Stream.iterate}, {@code Stream.generate}
 *       (must be bounded with {@code limit})</li>
 *   <li>Numeric ranges — {@code IntStream.range}, {@code rangeClosed}</li>
 *   <li>From text — {@code String.chars}, {@code Pattern.splitAsStream}</li>
 *   <li>Combining — {@code Stream.concat}</li>
 * </ul>
 *
 * @see org.example.streams.creation.StreamCreation
 */
package org.example.streams.creation;
