/**
 * PassStatus.java
 * Demonstrates:
 *  - 'final' class (cannot be subclassed)
 *  - 'public static final' constants
 *  - 'private' constructor (prevents instantiation of utility/constant class)
 */
public final class PassStatus {

    // Gate pass lifecycle status constants
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String CHECKED_OUT = "CHECKED_OUT";
    public static final String RETURNED = "RETURNED";

    // Standard late fine rate per hour in currency units
    public static final double FINE_PER_HOUR = 50.0;

    // Private constructor so no object of PassStatus can be created
    private PassStatus() {
        // Utility class: do not instantiate
    }
}
