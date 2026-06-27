package org.example.java21.dto;

/**
 * A <b>sealed</b> shape hierarchy: the permitted implementers are fixed to
 * {@link Circle} and {@link Rectangle}. Sealing lets a pattern-matching
 * {@code switch} over {@code Shape} be exhaustive without a {@code default}.
 */
public sealed interface Shape permits Circle, Rectangle {
}
