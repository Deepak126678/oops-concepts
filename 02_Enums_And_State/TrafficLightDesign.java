/**
 * Problem: Design the `Color` enum used by a `TrafficLight` controller.
 * The cycle is fixed: RED (30s) -> GREEN (25s) -> YELLOW (5s) -> RED (30s).
 *
 * Key OOP & Java Enum Concepts Demonstrated:
 * 1. Rich Enums (Data + Behavior):
 *    Unlike simple constants in C/C++, Java `enum` types are full classes.
 *    Each enum constant (`RED`, `GREEN`, `YELLOW`) is a singleton instance
 *    that can hold its own fields (`seconds`) and methods (`duration()`, `next()`).
 * 2. Private Enum Constructor:
 *    Enum constructors are implicitly `private` (called only when each constant
 *    is declared), ensuring a fixed, closed set of instances.
 * 3. Single Responsibility & Delegation (Tell, Don't Ask):
 *    `Color` owns the domain rules (duration and next-state transition).
 *    `TrafficLight` simply delegates `duration()` and `next()` to `current`,
 *    so cycle rules are never duplicated in the controller.
 * 4. Built-in Enum Utilities:
 *    `Color.values()` returns all constants in declaration order;
 *    `color.name()` returns the exact constant identifier (e.g., "RED").
 */
enum Color {
    // Each constant invokes the Color(int seconds) constructor once at class-load time
    RED(30),
    GREEN(25),
    YELLOW(5);

    // `final` ensures each constant's duration cannot be mutated after initialization
    private final int seconds;

    // Enum constructor (implicitly private; cannot be called with `new` externally)
    Color(int seconds) {
        this.seconds = seconds;
    }

    /**
     * Returns how long this signal colour lasts, in seconds.
     */
    public int duration() {
        return seconds;
    }

    /**
     * Returns the next colour in the repeating traffic-light cycle.
     * Encapsulating transitions here keeps `TrafficLight` free of cycle logic.
     */
    public Color next() {
        switch (this) {
            case RED:
                return GREEN;
            case GREEN:
                return YELLOW;
            default: // YELLOW wraps back around to RED
                return RED;
        }
    }
}

class TrafficLight {
    // Holds the current state as a Color enum reference (never an arbitrary String)
    private Color current;

    public TrafficLight(String startColor) {
        // Default to RED if startColor is null or unrecognized
        Color parsed = Color.RED;
        for (Color color : Color.values()) {
            if (color.name().equalsIgnoreCase(startColor)) {
                parsed = color;
                break;
            }
        }
        this.current = parsed;
    }

    public String getColor() {
        return current.name();
    }

    public int getDuration() {
        return current.duration();
    }

    public String next() {
        current = current.next();
        return current.name();
    }

    public String describe() {
        return current.name() + " (" + current.duration() + "s)";
    }
}

public class TrafficLightDesign {
    public static void main(String[] args) {
        // Test 1: Case-insensitive start ("green" -> GREEN)
        TrafficLight light1 = new TrafficLight("green");
        System.out.println("Start: " + light1.describe());
        assert light1.getColor().equals("GREEN") : "Should match GREEN case-insensitively";
        assert light1.getDuration() == 25 : "GREEN duration should be 25s";
        assert light1.describe().equals("GREEN (25s)") : "describe() format mismatch";

        // Test 2: Unrecognized start defaults to RED
        TrafficLight light2 = new TrafficLight("purple");
        System.out.println("Fallback: " + light2.describe());
        assert light2.getColor().equals("RED") : "Unrecognized input should default to RED";
        assert light2.getDuration() == 30 : "RED duration should be 30s";

        // Test 3: Full repeating cycle RED -> GREEN -> YELLOW -> RED
        assert light2.next().equals("GREEN") : "RED should transition to GREEN";
        assert light2.describe().equals("GREEN (25s)");

        assert light2.next().equals("YELLOW") : "GREEN should transition to YELLOW";
        assert light2.describe().equals("YELLOW (5s)");

        assert light2.next().equals("RED") : "YELLOW should transition back to RED";
        assert light2.describe().equals("RED (30s)");

        System.out.println("All TrafficLightDesign tests passed!");
    }
}
