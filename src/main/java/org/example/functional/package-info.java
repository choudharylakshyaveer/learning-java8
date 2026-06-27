/**
 * <h1>Java 8 Functional Programming Backbone</h1>
 *
 * Streams are built on four language/library features introduced in Java 8.
 * This package teaches each one directly, with the same example-driven style as
 * {@link org.example.streams}:
 * <ul>
 *   <li>{@link org.example.functional.FunctionalInterfaces} — the built-in
 *       {@code java.util.function} interfaces ({@code Function},
 *       {@code Predicate}, {@code Consumer}, {@code Supplier}, the {@code Bi*}
 *       and primitive specialisations) and their default-method combinators.</li>
 *   <li>{@link org.example.functional.MethodReferences} — the four kinds of
 *       method reference and what each desugars to.</li>
 *   <li>{@link org.example.functional.OptionalDemo} — every {@link java.util.Optional}
 *       method and the idioms that replace {@code null} checks.</li>
 *   <li>{@link org.example.functional.ComparatorDemo} — the Java 8
 *       {@link java.util.Comparator} factory and default methods that power
 *       {@code sorted(...)}.</li>
 * </ul>
 *
 * Understanding these makes every stream pipeline read naturally — a lambda is
 * just an instance of a functional interface, and a method reference is a
 * shorthand lambda.
 */
package org.example.functional;
