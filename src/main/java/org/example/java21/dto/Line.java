package org.example.java21.dto;

/**
 * A line segment between two {@link Point}s. Being a {@code record} of records,
 * it supports <b>nested</b> record patterns, e.g.
 * {@code case Line(Point(var x1, var y1), Point(var x2, var y2))}.
 *
 * @param start the starting point
 * @param end   the ending point
 */
public record Line(Point start, Point end) {
}
