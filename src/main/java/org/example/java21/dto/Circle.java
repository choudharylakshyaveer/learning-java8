package org.example.java21.dto;

/**
 * A circle defined by its center {@link Point} and radius. Permitted member of
 * the sealed {@link Shape} hierarchy; destructurable via record patterns, e.g.
 * {@code case Circle(Point(var cx, var cy), double r)}.
 *
 * @param center the center point
 * @param radius the radius
 */
public record Circle(Point center, double radius) implements Shape {
}
