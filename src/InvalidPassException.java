/**
 * InvalidPassException.java
 * Demonstrates:
 *  - User-defined checked exception (extends Exception)
 *  - Default and parameterized constructors using 'super'
 */
public class InvalidPassException extends Exception {

    private static final long serialVersionUID = 1L;

    // Default constructor
    public InvalidPassException() {
        super("Invalid gate pass details or state transition.");
    }

    // Parameterized constructor
    public InvalidPassException(String message) {
        super(message);
    }
}
