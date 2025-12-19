# Bonus: Design Patterns

## Selected Pattern: Strategy Pattern

### 1. Definition
The **Strategy Pattern** is a behavioral design pattern that enables selecting an algorithm at runtime. It defines a family of algorithms, encapsulates each one, and makes them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

### 2. Application in Project
In the "Drone Delivery Simulation", we applied the Strategy Pattern (via Polymorphism) to the **Energy Consumption Logic**.

The abstract `Drone` class defines the contract:
```java
public abstract double calculateConsumption(double distance);
```

Each concrete drone class (`StandardDrone`, `ExpressDrone`, `HeavyDrone`) implements a specific "strategy" for consuming battery:
- **StandardDrone**: `distance * 3.0`
- **ExpressDrone**: `distance * 4.0`
- **HeavyDrone**: `distance * 5.0`

While this is often just called "Polymorphism" in basic OOP, it is the structural basis for the Strategy Pattern where the behavior (consumption calculation) varies based on the object instance (Context) without changing the simulation logic (Client).

### 3. Potential Enhancements (Singleton Pattern)
Another pattern that fits this project well is the **Singleton Pattern** for the `ControlCenter`.

**Why?**
A city typically has only one main Control Center managing the fleet. Ensuring there is exactly one instance of `ControlCenter` prevents inconsistent states (like two control centers assigning the same drone).

**Implementation Sketch:**
```java
public class ControlCenter {
    private static ControlCenter instance;
    // ... setup ...

    private ControlCenter(Position base, Map map) {
        // private constructor
    }

    public static ControlCenter getInstance(Position base, Map map) {
        if (instance == null) {
            instance = new ControlCenter(base, map);
        }
        return instance;
    }
}
```

This would ensure global access to the single point of truth for the system state.
