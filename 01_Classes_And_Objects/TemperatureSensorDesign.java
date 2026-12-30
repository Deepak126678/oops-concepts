import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Problem: Design a `TemperatureSensor` class that records whole-number
 * temperature readings in [-50, 150] while protecting its internal history.
 *
 * Key OOP Concepts & Why They Are Used Here:
 * 1. Encapsulation (`private final List<Integer> tempReading`):
 *    - Making the list `private` prevents callers from bypassing `addReading()`
 *      and inserting invalid values (e.g., 999) directly into the history.
 *    - `final` ensures the list reference itself is never reassigned after construction.
 * 2. Defensive Copying (`getReadings()`):
 *    - Why return a new `int[]` instead of exposing the internal `List`?
 *      If a getter returned the internal `List` directly, a caller could call
 *      `sensor.getReadings().add(999)` or `clear()`, silently corrupting the
 *      sensor's state. Returning a fresh copy guarantees true encapsulation.
 * 3. Invariant Enforcement (Input Validation):
 *    - `addReading(int value)` enforces the domain rule `-50 <= value <= 150`
 *      at the single point of entry, so the internal history is always valid.
 * 4. Safe Empty-State Handling:
 *    - `getAverage()` checks `isEmpty()` first to avoid division by zero.
 */
class TemperatureSensor {
    // Encapsulated history: only modified via addReading()
    private final List<Integer> tempReading = new ArrayList<>();

    public TemperatureSensor() {
    }

    /**
     * Records a reading if it falls within [-50, 150] inclusive.
     *
     * @param value temperature reading to record
     * @return true if accepted and stored; false if out of range (history unchanged)
     */
    public boolean addReading(int value) {
        if (value >= -50 && value <= 150) {
            tempReading.add(value);
            return true;
        }
        return false;
    }

    /**
     * @return total number of accepted readings
     */
    public int getReadingCount() {
        return tempReading.size();
    }

    /**
     * Computes the arithmetic mean of all accepted readings.
     *
     * @return average temperature, or 0 if no readings have been recorded
     */
    public double getAverage() {
        if (tempReading.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (int val : tempReading) {
            sum += val;
        }
        return sum / tempReading.size();
    }

    /**
     * Returns a defensive copy of all accepted readings in insertion order.
     * Modifying the returned array has zero effect on the sensor's internal state.
     *
     * @return new int[] containing the recorded readings
     */
    public int[] getReadings() {
        int[] copy = new int[tempReading.size()];
        for (int i = 0; i < tempReading.size(); i++) {
            copy[i] = tempReading.get(i);
        }
        return copy;
    }
}

public class TemperatureSensorDesign {
    public static void main(String[] args) {
        // Test 1: Empty sensor
        TemperatureSensor sensor = new TemperatureSensor();
        assert sensor.getReadingCount() == 0 : "New sensor should have 0 readings";
        assert sensor.getAverage() == 0.0 : "Empty sensor average should be 0";
        assert sensor.getReadings().length == 0 : "Empty sensor readings should be empty";

        // Test 2: Boundary validation (-50 and 150 accepted; -51 and 151 rejected)
        assert sensor.addReading(-50) : "-50 should be accepted (lower bound)";
        assert sensor.addReading(150) : "150 should be accepted (upper bound)";
        assert !sensor.addReading(-51) : "-51 should be rejected";
        assert !sensor.addReading(151) : "151 should be rejected";
        assert sensor.addReading(20) : "20 should be accepted";

        assert sensor.getReadingCount() == 3 : "Should have 3 accepted readings";
        assert Math.abs(sensor.getAverage() - 40.0) < 1e-9 : "Average of [-50, 150, 20] should be 40.0";

        // Test 3: Insertion order & defensive copy protection
        int[] snapshot = sensor.getReadings();
        System.out.println("Recorded readings: " + Arrays.toString(snapshot));
        assert Arrays.equals(snapshot, new int[]{-50, 150, 20}) : "Insertion order mismatch";

        // Mutate the returned array and verify internal state is unaffected
        snapshot[0] = 9999;
        assert Arrays.equals(sensor.getReadings(), new int[]{-50, 150, 20})
            : "Mutating returned array must not affect internal readings";

        System.out.println("Average: " + sensor.getAverage());
        System.out.println("All TemperatureSensorDesign tests passed!");
    }
}
