package org.example.java21.dto;

/**
 * An axis-aligned rectangle defined by two opposite corner {@link Point}s.
 * Permitted member of the sealed {@link Shape} hierarchy; destructurable via
 * nested record patterns.
 *
 * @param topLeft     one corner
 * @param bottomRight the opposite corner
 */
public record Rectangle(Point topLeft, Point bottomRight) implements Shape {
}
