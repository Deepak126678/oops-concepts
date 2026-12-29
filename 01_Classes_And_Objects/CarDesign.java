/**
 * Problem: Design a Car class that remembers both its identity (brand and model)
 * and its current speed as it is driven.
 *
 * Concepts demonstrated:
 * - Encapsulation: Fields are private; state changes only through controlled methods.
 * - Immutability of identity: `brand` and `model` are `final` so they never change
 *   for the lifetime of the object.
 * - State invariant: `speed` starts at 0 and is never allowed to become negative.
 */
class Car {
    // Identity fields: fixed for the lifetime of the Car object
    private final String brand;
    private final String model;

    // Mutable state: starts at 0 km/h for every new Car
    private int speed;

    /**
     * Creates a new Car with the given brand and model, starting at 0 km/h.
     *
     * @param brand the car's brand/manufacturer
     * @param model the car's model name
     */
    public Car(String brand, String model) {
        this.brand = brand;
        this.model = model;
        this.speed = 0;
    }

    /**
     * Increases the current speed by the given amount, stores it, and returns the new speed.
     *
     * @param amount the speed increase in km/h
     * @return the updated speed in km/h
     */
    public int accelerate(int amount) {
        speed += amount;
        return speed;
    }

    /**
     * Decreases the current speed by the given amount, clamping at 0 if it would go negative.
     *
     * @param amount the speed decrease in km/h
     * @return the updated speed in km/h (minimum 0)
     */
    public int brake(int amount) {
        speed -= amount;
        // Clamp speed to 0 so a car cannot have negative speed
        if (speed < 0) {
            speed = 0;
        }
        return speed;
    }

    /**
     * Returns the car's current speed without modifying its state.
     *
     * @return the current speed in km/h
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * Returns a formatted description of the car's identity and current speed.
     *
     * @return string in the format "<brand> <model> at <speed> km/h"
     */
    public String describe() {
        return brand + " " + model + " at " + speed + " km/h";
    }
}

public class CarDesign {
    public static void main(String[] args) {
        // Test 1: Initial state
        Car car = new Car("Toyota", "Corolla");
        System.out.println(car.describe()); // Expected: Toyota Corolla at 0 km/h
        assert car.getSpeed() == 0 : "Initial speed should be 0";

        // Test 2: Cumulative acceleration (20 + 15 = 35)
        System.out.println("Accelerate 20 -> " + car.accelerate(20)); // Expected: 20
        System.out.println("Accelerate 15 -> " + car.accelerate(15)); // Expected: 35
        assert car.getSpeed() == 35 : "Speed should be 35 after cumulative acceleration";
        System.out.println(car.describe()); // Expected: Toyota Corolla at 35 km/h

        // Test 3: Partial braking (35 - 10 = 25)
        System.out.println("Brake 10 -> " + car.brake(10)); // Expected: 25
        assert car.getSpeed() == 25 : "Speed should be 25 after braking 10";

        // Test 4: Over-braking clamps to 0 (25 - 50 -> 0)
        System.out.println("Brake 50 -> " + car.brake(50)); // Expected: 0
        assert car.getSpeed() == 0 : "Speed should clamp to 0";
        System.out.println(car.describe()); // Expected: Toyota Corolla at 0 km/h

        System.out.println("All CarDesign tests passed!");
    }
}
