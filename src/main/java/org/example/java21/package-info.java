/**
 * <h1>Java 21 (LTS) - Working Examples</h1>
 *
 * Runnable, in-depth demonstrations of the <b>finalized</b> Java 21 language and
 * API features. Every class has a {@code main} method and prints what it does,
 * so you can run each one and read the output alongside the code.
 *
 * <h2>What is covered (all final in 21, no preview flags needed)</h2>
 * <ul>
 *   <li>{@link org.example.java21.VirtualThreads} - JEP 444, Project Loom:
 *       millions of cheap threads, {@code Thread.ofVirtual()},
 *       {@code newVirtualThreadPerTaskExecutor()}.</li>
 *   <li>{@link org.example.java21.PatternMatchingSwitch} - JEP 441: type
 *       patterns in {@code switch}, guarded patterns ({@code when}), null
 *       handling, exhaustiveness over sealed types.</li>
 *   <li>{@link org.example.java21.RecordPatterns} - JEP 440: destructuring
 *       records in {@code instanceof} and {@code switch}, including nested
 *       patterns.</li>
 *   <li>{@link org.example.java21.SequencedCollections} - JEP 431:
 *       {@code SequencedCollection}/{@code SequencedSet}/{@code SequencedMap},
 *       {@code getFirst}/{@code getLast}/{@code addFirst}/{@code reversed}.</li>
 *   <li>{@link org.example.java21.ShapeAreaApp} - a real-world combination of
 *       sealed interfaces + records + record patterns + pattern-matching
 *       {@code switch} working together.</li>
 * </ul>
 *
 * <h2>Deliberately omitted</h2>
 * Java 21 <i>preview</i> features (String Templates, Unnamed Classes/instance
 * main, Scoped Values, Structured Concurrency) are not included here: preview
 * features are tied to a specific JDK version and do not compile at language
 * level 21 on a newer JDK. See {@code docs/java21-features.md} for their write-up.
 */
package org.example.java21;
