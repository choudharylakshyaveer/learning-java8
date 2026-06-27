package org.example.java21.dto;

/**
 * Immutable 2D point. A {@code record}, so it can be <b>destructured</b> by Java
 * 21 record patterns (e.g. {@code case Point(int x, int y)}).
 *
 * @param x the x coordinate
 * @param y the y coordinate
 */
public record Point(int x, int y) {
}
