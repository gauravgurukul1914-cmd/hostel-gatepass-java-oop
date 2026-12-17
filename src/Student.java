import java.io.BufferedReader;
import java.io.IOException;

/**
 * Student.java
 * Demonstrates:
 *  - Single Inheritance: Student extends User
 *  - Multilevel Inheritance: SeniorStudent extends Student (User -> Student -> SeniorStudent)
 *  - 'super' keyword for constructor calls and overridden method calls
 *  - Default, Parameterized, and Copy constructors in both classes
 */
public class Student extends User {

    protected String rollNo;
    protected String roomNo;

    // Default constructor
    public Student() {
        super("STU-000", "Default Student", "Hostel-A");
        this.rollNo = "R-000";
        this.roomNo = "101";
    }

    // Parameterized constructor
    public Student(String userId, String name, String hostel, String rollNo, String roomNo) {
        super(userId, name, hostel);
        this.rollNo = (rollNo == null || rollNo.trim().isEmpty()) ? "R-000" : rollNo.trim();
        this.roomNo = (roomNo == null || roomNo.trim().isEmpty()) ? "101" : roomNo.trim();
    }

    // Copy constructor
    public Student(Student other) {
        super(other); // Calls User(User other)
        this.rollNo = other.rollNo;
        this.roomNo = other.roomNo;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getRoomNo() {
        return roomNo;
    }

    // Allowed hours for regular students (from Approver interface constant)
    public int getAllowedDayHours() {
        return Approver.MAX_DAY_HOURS;
    }

    @Override
    public void getValue(BufferedReader br) throws IOException {
        super.getValue(br); // Call parent input method
        System.out.print("Enter Roll Number: ");
        String r = br.readLine();
        if (r != null && !r.trim().isEmpty()) {
            this.rollNo = r.trim();
        }
        System.out.print("Enter Room Number: ");
        String rm = br.readLine();
        if (rm != null && !rm.trim().isEmpty()) {
            this.roomNo = rm.trim();
        }
    }

    @Override
    public void displayValue() {
        super.displayValue(); // Call parent display method
        System.out.println("Roll No : " + rollNo);
        System.out.println("Room No : " + roomNo);
    }

    @Override
    public void displayRoleDetails() {
        System.out.println("Role    : Regular Student (Max Day Pass: " + getAllowedDayHours() + " hrs)");
    }
}

/**
 * SeniorStudent demonstrates Multilevel Inheritance:
 * User -> Student -> SeniorStudent
 */
class SeniorStudent extends Student {

    public static final int EXTRA_ALLOWED_HOURS = 2;
    private int yearOfStudy;

    // Default constructor
    public SeniorStudent() {
        super("SNR-000", "Default Senior", "Hostel-A", "SR-000", "301");
        this.yearOfStudy = 3;
    }

    // Parameterized constructor
    public SeniorStudent(String userId, String name, String hostel,
                         String rollNo, String roomNo, int yearOfStudy) {
        super(userId, name, hostel, rollNo, roomNo);
        this.yearOfStudy = (yearOfStudy < 2) ? 3 : yearOfStudy;
    }

    // Copy constructor
    public SeniorStudent(SeniorStudent other) {
        super(other); // Calls Student(Student other)
        this.yearOfStudy = other.yearOfStudy;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    // Senior students get +2 extra hours on Day Pass
    @Override
    public int getAllowedDayHours() {
        return super.getAllowedDayHours() + EXTRA_ALLOWED_HOURS;
    }

    @Override
    public void getValue(BufferedReader br) throws IOException {
        super.getValue(br);
        System.out.print("Enter Year of Study (e.g., 3 or 4): ");
        String yrInput = br.readLine();
        if (yrInput != null && !yrInput.trim().isEmpty()) {
            int parsed = Integer.parseInt(yrInput.trim());
            this.yearOfStudy = (parsed < 1) ? 3 : parsed;
        }
    }

    @Override
    public void displayValue() {
        super.displayValue();
        System.out.println("Year    : " + yearOfStudy + " (Senior Student)");
    }

    @Override
    public void displayRoleDetails() {
        System.out.println("Role    : Senior Student [Year " + yearOfStudy
                + "] (Max Day Pass: " + getAllowedDayHours() + " hrs, +2 bonus hrs)");
    }
}
