package org.example.java21;

import org.example.java21.dto.Circle;
import org.example.java21.dto.Line;
import org.example.java21.dto.Point;
import org.example.java21.dto.Rectangle;
import org.example.java21.dto.Shape;

/**
 * <b>Record Patterns</b> (JEP 440, final in Java 21).
 * <p>
 * A record pattern <b>destructures</b> a record, binding its components to
 * variables directly in an {@code instanceof} test or a {@code switch} case -
 * no manual accessor calls. Patterns <b>nest</b>, so you can pull values out of
 * records inside records in one line.
 * <p>
 * The record types used here live in the {@code org.example.dao} package:
 * {@link Point}, {@link Line}, and the sealed {@link Shape} hierarchy
 * ({@link Circle}, {@link Rectangle}).
 */
public class RecordPatterns {

    /**
     * Record pattern in {@code instanceof}: if {@code obj} is a {@link Point},
     * bind its components {@code x} and {@code y} in one step. Compare with the
     * old way: {@code Point p = (Point) obj; int x = p.x();}.
     *
     * @param obj any object
     * @return "x+y" if a Point, else "not a point"
     */
    public static String sumIfPoint(Object obj) {
        if (obj instanceof Point(int x, int y)) {   // destructured here
            return "sum=" + (x + y);
        }
        return "not a point";
    }

    /**
     * <b>Nested</b> record patterns: destructure a {@link Line} and, inside it,
     * its two {@link Point}s, all in a single pattern. {@code var} can replace a
     * component type to let the compiler infer it.
     *
     * @param line a line
     * @return Manhattan length between its endpoints
     */
    public static int manhattanLength(Line line) {
        if (line instanceof Line(Point(var x1, var y1), Point(var x2, var y2))) {
            return Math.abs(x2 - x1) + Math.abs(y2 - y1);
        }
        return -1;
    }

    /**
     * Record patterns in an exhaustive {@code switch} over the sealed
     * {@link Shape} type, with nested destructuring to read a circle's center
     * coordinates directly. No {@code default} needed - the hierarchy is sealed.
     *
     * @param shape the shape
     * @return a description built from destructured components
     */
    public static String describe(Shape shape) {
        return switch (shape) {
            case Circle(Point(var cx, var cy), double r) ->
                    "Circle r=" + r + " at (" + cx + "," + cy + ")";
            case Rectangle(Point(var x1, var y1), Point(var x2, var y2)) ->
                    "Rectangle " + Math.abs(x2 - x1) + "x" + Math.abs(y2 - y1);
        };
    }

    /**
     * Guarded record pattern: combine destructuring with a {@code when} guard -
     * here, detect a circle centered at the origin.
     *
     * @param shape the shape
     * @return true only for a circle whose center is (0,0)
     */
    public static boolean isAtOrigin(Shape shape) {
        return switch (shape) {
            case Circle(Point(var x, var y), var r) when x == 0 && y == 0 -> true;
            default -> false;
        };
    }

    /** Runs every record-pattern demo. */
    public static void main(String[] args) {
        System.out.println("sumIfPoint(Point 3,4):  " + sumIfPoint(new Point(3, 4)));
        System.out.println("sumIfPoint(\"x\"):        " + sumIfPoint("x"));

        Line line = new Line(new Point(1, 1), new Point(4, 5));
        System.out.println("manhattanLength:        " + manhattanLength(line));

        Shape c = new Circle(new Point(0, 0), 2.5);
        Shape r = new Rectangle(new Point(0, 0), new Point(3, 2));
        System.out.println("describe(circle):       " + describe(c));
        System.out.println("describe(rectangle):    " + describe(r));
        System.out.println("isAtOrigin(circle):     " + isAtOrigin(c));
    }
}
