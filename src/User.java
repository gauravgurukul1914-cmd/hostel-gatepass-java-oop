import java.io.BufferedReader;
import java.io.IOException;

/**
 * User.java
 * Demonstrates:
 *  - Abstract class implementing Marker interface (Trackable)
 *  - 'private final' variable (userId)
 *  - 'protected' fields inherited by subclasses
 *  - Default (with 'this(...)' chaining), Parameterized, and Copy constructors
 *  - 'final' method (getUserId)
 *  - User-defined getValue(BufferedReader) and displayValue() methods
 *  - Abstract method displayRoleDetails()
 */
public abstract class User implements Trackable {

    private final String userId;
    protected String name;
    protected String hostel;

    // Default constructor chaining to parameterized constructor using 'this(...)'
    public User() {
        this("USR-000", "Unnamed User", "Hostel-A");
    }

    // Parameterized constructor
    public User(String userId, String name, String hostel) {
        this.userId = (userId == null || userId.trim().isEmpty()) ? "USR-000" : userId.trim();
        this.name = (name == null || name.trim().isEmpty()) ? "Unnamed User" : name.trim();
        this.hostel = (hostel == null || hostel.trim().isEmpty()) ? "Hostel-A" : hostel.trim();
    }

    // Copy constructor
    public User(User other) {
        this.userId = other.userId;
        this.name = other.name;
        this.hostel = other.hostel;
    }

    // 'final' method: subclasses cannot override userId retrieval
    public final String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getHostel() {
        return hostel;
    }

    // User-defined input method using BufferedReader
    public void getValue(BufferedReader br) throws IOException {
        System.out.print("Enter Name: ");
        String inputName = br.readLine();
        if (inputName != null && !inputName.trim().isEmpty()) {
            this.name = inputName.trim();
        }

        System.out.print("Enter Hostel (press Enter to keep '" + this.hostel + "'): ");
        String inputHostel = br.readLine();
        if (inputHostel != null && !inputHostel.trim().isEmpty()) {
            this.hostel = inputHostel.trim();
        }
    }

    // User-defined display method
    public void displayValue() {
        System.out.println("User ID : " + userId);
        System.out.println("Name    : " + name);
        System.out.println("Hostel  : " + hostel);
    }

    // Abstract method to be implemented by subclasses
    public abstract void displayRoleDetails();
}
