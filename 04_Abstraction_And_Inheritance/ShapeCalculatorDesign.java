import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Problem: Design the `Shape` abstraction and concrete `Circle` and `Rectangle`
 * classes used by `ShapeCalculator`, without type-checking (`instanceof` / `if-else`)
 * inside the calculator.
 *
 * Key OOP Concepts & Why They Are Used Here:
 * 1. Abstract Class (`abstract class Shape`) vs Interface:
 *    - Why an `abstract class` here instead of an `interface`?
 *      Unlike `EditorPlugin` (which had no shared state or code), every `Shape`
 *      shares common state (`shapeName`) and common formatting logic (`describe()`).
 *      An `abstract class` lets us define that shared code once in the parent
 *      while forcing subclasses to implement `area()` and `perimeter()`.
 * 2. Template Method Pattern (`describe()`):
 *    - `Shape.describe()` is a concrete method that calls the abstract methods
 *      `area()` and `perimeter()`. At runtime, Java dispatches those calls to the
 *      subclass (`Circle` or `Rectangle`), so `describe()` never needs to be
 *      rewritten or modified when new shapes are added.
 * 3. Polymorphism & Open/Closed Principle (OCP):
 *    - `ShapeCalculator` stores `List<Shape>` and calls `s.area()`, `s.perimeter()`,
 *      and `s.describe()` uniformly. Adding a `Triangle` later requires zero
 *      changes to `totalArea()` or `describe()`.
 * 4. `protected` Constructor on `Shape`:
 *    - `protected Shape(String shapeName)` prevents callers from instantiating
 *      `new Shape(...)` directly while allowing subclasses to call `super(...)`.
 */
abstract class Shape {
    // Shared identity field inherited by all concrete shapes
    private final String shapeName;

    // Protected constructor: only subclasses can invoke super(shapeName)
    protected Shape(String shapeName) {
        this.shapeName = shapeName;
    }

    // Abstract contract: each concrete shape owns its own geometry formulas
    public abstract double area();

    public abstract double perimeter();

    /**
     * Template method: formats the shape's name along with its polymorphic
     * area and perimeter to exactly two decimal places.
     */
    public String describe() {
        return String.format(Locale.US,
                "Shape: %s, Area: %.2f, Perimeter: %.2f",
                shapeName, area(), perimeter());
    }
}

/**
 * Concrete Circle shape encapsulating its radius and circle formulas.
 */
class Circle extends Shape {
    private final double radius;

    public Circle(double radius) {
        super("Circle");
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }
}

/**
 * Concrete Rectangle shape encapsulating its dimensions and rectangle formulas.
 */
class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(double width, double height) {
        super("Rectangle");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }
}

/**
 * Client/Calculator class that works exclusively through the `Shape` abstraction.
 */
class ShapeCalculator {
    private final List<Shape> shapes = new ArrayList<>();

    public ShapeCalculator() {
    }

    public int addCircle(double radius) {
        shapes.add(new Circle(radius));
        return shapes.size() - 1;
    }

    public int addRectangle(double width, double height) {
        shapes.add(new Rectangle(width, height));
        return shapes.size() - 1;
    }

    public double area(int index) {
        return shapes.get(index).area();
    }

    public double perimeter(int index) {
        return shapes.get(index).perimeter();
    }

    public String describe(int index) {
        return shapes.get(index).describe();
    }

    public double totalArea() {
        double total = 0;
        // Full-precision sum without intermediate rounding
        for (Shape shape : shapes) {
            total += shape.area();
        }
        return total;
    }
}

public class ShapeCalculatorDesign {
    public static void main(String[] args) {
        ShapeCalculator calc = new ShapeCalculator();

        // Test 1: Adding shapes returns 0-based insertion indices
        int idx0 = calc.addCircle(5.0);
        int idx1 = calc.addRectangle(4.0, 6.0);
        assert idx0 == 0 : "First shape index should be 0";
        assert idx1 == 1 : "Second shape index should be 1";

        // Test 2: Individual area & perimeter formulas
        double expectedCircleArea = Math.PI * 25.0;
        double expectedCirclePerim = 2 * Math.PI * 5.0;
        assert Math.abs(calc.area(0) - expectedCircleArea) < 1e-9;
        assert Math.abs(calc.perimeter(0) - expectedCirclePerim) < 1e-9;

        assert Math.abs(calc.area(1) - 24.0) < 1e-9;
        assert Math.abs(calc.perimeter(1) - 20.0) < 1e-9;

        // Test 3: Formatted describe() output
        System.out.println(calc.describe(0));
        System.out.println(calc.describe(1));
        assert calc.describe(0).equals("Shape: Circle, Area: 78.54, Perimeter: 31.42");
        assert calc.describe(1).equals("Shape: Rectangle, Area: 24.00, Perimeter: 20.00");

        // Test 4: Full-precision totalArea()
        double expectedTotal = expectedCircleArea + 24.0;
        assert Math.abs(calc.totalArea() - expectedTotal) < 1e-9
            : "totalArea() must sum full-precision areas";

        System.out.println("Total Area: " + calc.totalArea());
        System.out.println("All ShapeCalculatorDesign tests passed!");
    }
}
