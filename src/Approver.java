/**
 * Approver.java
 * Demonstrates all 4 types of interfaces in Java:
 *  1. Standard interface (Approver)
 *  2. Marker interface (Trackable)
 *  3. Functional interface (FineCalculator)
 *  4. Interface inheritance (SeniorApprover extends Approver)
 */

// 1. Standard Interface
public interface Approver {
    // Implicitly public static final
    int MAX_DAY_HOURS = 12;

    void approvePass(GatePass pass) throws InvalidPassException;

    void rejectPass(GatePass pass) throws InvalidPassException;
}

// 2. Marker Interface (empty body: tags classes whose objects can be tracked)
interface Trackable {
    // No methods or fields
}

// 3. Functional Interface (exactly one abstract method)
@FunctionalInterface
interface FineCalculator {
    double calculateFine(int lateHours);
}

// 4. Interface Inheritance (extends another interface)
interface SeniorApprover extends Approver {
    void overrideDecision(GatePass pass, String newStatus) throws InvalidPassException;
}
