package org.example.java21;

import java.util.List;

/**
 * <b>Putting Java 21 together</b>: a small but realistic example combining four
 * features so you see how they reinforce each other:
 * <ul>
 *   <li><b>Sealed interface</b> - closes the {@code Shape} hierarchy.</li>
 *   <li><b>Records</b> - concise, immutable shape data.</li>
 *   <li><b>Record patterns</b> - destructure shapes to read their fields.</li>
 *   <li><b>Pattern-matching switch</b> - exhaustive dispatch, no {@code default},
 *       no casts.</li>
 * </ul>
 * Because {@code Shape} is sealed, the {@code area} switch is checked for
 * exhaustiveness at compile time: add a new shape and this file won't compile
 * until you handle it.
 */
public class ShapeAreaApp {

    /** Closed set of shapes - the compiler knows every implementer. */
    sealed interface Shape permits Circle, Rectangle, Triangle, CompositeShape {}

    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}
    /** A shape made of other shapes - shows nested/recursive modelling. */
    record CompositeShape(List<Shape> parts) implements Shape {}

    /**
     * Compute area via an exhaustive pattern-matching switch with record
     * destructuring. The {@code CompositeShape} arm recurses. No {@code default}
     * branch: the sealed hierarchy guarantees completeness.
     *
     * @param shape any shape
     * @return its area
     */
    public static double area(Shape shape) {
        return switch (shape) {
            case Circle(double r)                 -> Math.PI * r * r;
            case Rectangle(double w, double h)    -> w * h;
            case Triangle(double b, double h)     -> 0.5 * b * h;
            case CompositeShape(List<Shape> parts) ->
                    parts.stream().mapToDouble(ShapeAreaApp::area).sum();
        };
    }

    /**
     * Classify a shape by area using a guarded switch over the computed value -
     * shows guards ({@code when}) cooperating with the model.
     *
     * @param shape the shape
     * @return size band
     */
    public static String sizeBand(Shape shape) {
        double a = area(shape);
        return switch (shape) {
            case Shape s when a < 10   -> "small";
            case Shape s when a < 100  -> "medium";
            default                    -> "large";
        };
    }

    /** Runs the combined demo. */
    public static void main(String[] args) {
        List<Shape> shapes = List.of(
                new Circle(2),
                new Rectangle(3, 4),
                new Triangle(6, 8),
                new CompositeShape(List.of(new Circle(1), new Rectangle(2, 2)))
        );

        for (Shape s : shapes) {
            System.out.printf("%-40s area=%.2f band=%s%n",
                    s, area(s), sizeBand(s));
        }

        double totalArea = shapes.stream().mapToDouble(ShapeAreaApp::area).sum();
        System.out.printf("Total area of all shapes: %.2f%n", totalArea);
    }
}
