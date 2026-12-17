import java.io.BufferedReader;
import java.io.IOException;

/**
 * GatePass.java
 * Demonstrates:
 *  - Abstract class implementing Marker interface (Trackable)
 *  - Default, Parameterized, and Copy constructors
 *  - Basic mathematical operations (duration, lateHours, lateFine)
 *  - Method Overloading: setPassDetails (1 & 3 args), calculateFine (1 & 2 args)
 *  - StringBuffer (buildPassSlip) and StringBuilder (buildFileRecord)
 *  - finalize() method with @SuppressWarnings({"deprecation", "removal"})
 *  - Subclasses DayPass and OvernightPass in the same file
 */
public abstract class GatePass implements Trackable {

    private final String passId;
    protected Student applicant;
    protected String reason;
    protected int outHour;        // 0 to 23 (24-hour format)
    protected int expectedInHour; // 0 to 23 (24-hour format)
    protected int actualInHour;   // -1 until returned
    protected int lateHours;
    protected double lateFine;
    protected String status;

    // Default constructor
    public GatePass() {
        this("GP-000", new Student(), "General Outing", 9, 17);
    }

    // Parameterized constructor
    public GatePass(String passId, Student applicant, String reason, int outHour, int expectedInHour) {
        this.passId = (passId == null || passId.trim().isEmpty()) ? "GP-000" : passId.trim();
        this.applicant = (applicant == null) ? new Student() : applicant;
        this.reason = (reason == null || reason.trim().isEmpty()) ? "Personal Work" : reason.trim();
        this.outHour = outHour;
        this.expectedInHour = expectedInHour;
        this.actualInHour = -1;
        this.lateHours = 0;
        this.lateFine = 0.0;
        this.status = PassStatus.PENDING;
    }

    // Copy constructor
    public GatePass(GatePass other) {
        this.passId = other.passId + "-COPY";
        // Deep copy applicant using appropriate copy constructor
        if (other.applicant instanceof SeniorStudent) {
            this.applicant = new SeniorStudent((SeniorStudent) other.applicant);
        } else {
            this.applicant = new Student(other.applicant);
        }
        this.reason = other.reason;
        this.outHour = other.outHour;
        this.expectedInHour = other.expectedInHour;
        this.actualInHour = other.actualInHour;
        this.lateHours = other.lateHours;
        this.lateFine = other.lateFine;
        this.status = other.status;
    }

    // Getters and setters
    public final String getPassId() {
        return passId;
    }

    public Student getApplicant() {
        return applicant;
    }

    public String getReason() {
        return reason;
    }

    public int getOutHour() {
        return outHour;
    }

    public int getExpectedInHour() {
        return expectedInHour;
    }

    public int getActualInHour() {
        return actualInHour;
    }

    public int getLateHours() {
        return lateHours;
    }

    public double getLateFine() {
        return lateFine;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // --- Method Overloading Pair 1: setPassDetails ---
    public void setPassDetails(String reason) {
        if (reason != null && !reason.trim().isEmpty()) {
            this.reason = reason.trim();
        }
    }

    public void setPassDetails(String reason, int outHour, int expectedInHour) {
        setPassDetails(reason);
        this.outHour = outHour;
        this.expectedInHour = expectedInHour;
    }

    // --- Method Overloading Pair 2: calculateFine ---
    // Uses default fine rate from PassStatus
    public double calculateFine(int lateHours) {
        return calculateFine(lateHours, PassStatus.FINE_PER_HOUR);
    }

    // Uses custom fine rate
    public double calculateFine(int lateHours, double customRate) {
        if (lateHours <= 0 || customRate <= 0) {
            return 0.0;
        }
        return lateHours * customRate;
    }

    // Basic mathematical operation: duration in hours
    public int calculateDuration() {
        return expectedInHour - outHour;
    }

    // Mark pass as CHECKED_OUT
    public void checkOut() throws InvalidPassException {
        if (!PassStatus.APPROVED.equals(status)) {
            throw new InvalidPassException("Pass " + passId + " must be APPROVED before check-out. Current: " + status);
        }
        this.status = PassStatus.CHECKED_OUT;
    }

    // Mark pass as RETURNED and calculate late hours & fine
    public void returnPass(int actualInHour, double fineRate) throws InvalidPassException {
        if (!PassStatus.CHECKED_OUT.equals(status)) {
            throw new InvalidPassException("Pass " + passId + " must be CHECKED_OUT before return. Current: " + status);
        }
        if (actualInHour < 0 || actualInHour > 23) {
            throw new InvalidPassException("Actual return hour must be between 0 and 23.");
        }
        this.actualInHour = actualInHour;
        int diff = actualInHour - expectedInHour;
        this.lateHours = (diff > 0) ? diff : 0;
        // Demonstrates overloaded calculateFine
        if (fineRate == PassStatus.FINE_PER_HOUR) {
            this.lateFine = calculateFine(this.lateHours);
        } else {
            this.lateFine = calculateFine(this.lateHours, fineRate);
        }
        this.status = PassStatus.RETURNED;
    }

    // User-defined input method
    public void getValue(BufferedReader br) throws IOException, InvalidPassException {
        applicant.getValue(br);

        System.out.print("Enter Reason for Outing: ");
        String r = br.readLine();
        setPassDetails(r);

        System.out.print("Enter Out Hour (0-23): ");
        String outStr = br.readLine();
        if (outStr == null) {
            throw new IOException("Unexpected end of input.");
        }
        int outH = Integer.parseInt(outStr.trim());

        System.out.print("Enter Expected Return Hour (0-23): ");
        String inStr = br.readLine();
        if (inStr == null) {
            throw new IOException("Unexpected end of input.");
        }
        int inH = Integer.parseInt(inStr.trim());

        setPassDetails(this.reason, outH, inH);
    }

    // User-defined display method
    public void displayValue() {
        System.out.println("--------------------------------------------------");
        System.out.println("Pass ID   : " + passId + " [" + getPassType() + "]");
        System.out.println("Status    : " + status);
        applicant.displayValue();
        applicant.displayRoleDetails();
        System.out.println("Reason    : " + reason);
        System.out.println("Out Hour  : " + outHour + ":00 | Expected In: " + expectedInHour + ":00");
        System.out.println("Duration  : " + calculateDuration() + " hr(s)");
        if (actualInHour >= 0) {
            System.out.println("Actual In : " + actualInHour + ":00 | Late: " + lateHours
                    + " hr(s) | Fine: Rs. " + lateFine);
        } else {
            System.out.println("Late Fine : Rs. " + lateFine);
        }
    }

    // StringBuffer (thread-safe mutable string) for building a formatted pass slip
    public StringBuffer buildPassSlip() {
        StringBuffer sb = new StringBuffer();
        sb.append("=== HOSTEL GATE PASS SLIP ===\n");
        sb.append("Pass ID   : ").append(passId).append(" (").append(getPassType()).append(")\n");
        sb.append("Student   : ").append(applicant.getName())
          .append(" | Roll: ").append(applicant.getRollNo())
          .append(" | Room: ").append(applicant.getRoomNo()).append("\n");
        sb.append("Hostel    : ").append(applicant.getHostel()).append("\n");
        sb.append("Timing    : ").append(outHour).append(":00 -> ").append(expectedInHour)
          .append(":00 (").append(calculateDuration()).append(" hrs)\n");
        sb.append("Status    : ").append(status).append(" | Fine: Rs. ").append(lateFine).append("\n");
        return sb;
    }

    // StringBuilder (fast mutable string) for creating a file record line
    public StringBuilder buildFileRecord() {
        StringBuilder sb = new StringBuilder();
        sb.append(passId).append("|")
          .append(getPassType()).append("|")
          .append(applicant.getUserId()).append("|")
          .append(applicant.getName()).append("|")
          .append(applicant.getHostel()).append("|")
          .append(applicant.getRollNo()).append("|")
          .append(applicant.getRoomNo()).append("|")
          .append(reason).append("|")
          .append(outHour).append("|")
          .append(expectedInHour).append("|")
          .append(calculateDuration()).append("|")
          .append(status).append("|")
          .append(lateHours).append("|")
          .append(lateFine);
        return sb;
    }

    // Abstract methods to be implemented by DayPass and OvernightPass
    public abstract String getPassType();

    public abstract void validateDuration() throws InvalidPassException;

    // Deprecated finalize() method to demonstrate Garbage Collection hook
    @Override
    @SuppressWarnings({"deprecation", "removal"})
    protected void finalize() throws Throwable {
        try {
            System.out.println("[GC] finalize() executed for GatePass ID: " + passId);
        } finally {
            super.finalize();
        }
    }
}

/**
 * DayPass: same-day outing pass (must return on the same day within allowed hours).
 */
class DayPass extends GatePass {

    public DayPass() {
        super();
    }

    public DayPass(String passId, Student applicant, String reason, int outHour, int expectedInHour) {
        super(passId, applicant, reason, outHour, expectedInHour);
    }

    public DayPass(DayPass other) {
        super(other);
    }

    @Override
    public String getPassType() {
        return "DAY_PASS";
    }

    @Override
    public void validateDuration() throws InvalidPassException {
        if (outHour < 0 || outHour > 23 || expectedInHour < 0 || expectedInHour > 23) {
            throw new InvalidPassException("Hours must be between 0 and 23.");
        }
        int duration = calculateDuration();
        if (duration <= 0) {
            throw new InvalidPassException("For Day Pass, Expected Return Hour must be greater than Out Hour.");
        }
        int maxAllowed = applicant.getAllowedDayHours();
        if (duration > maxAllowed) {
            throw new InvalidPassException("Day Pass duration (" + duration + " hrs) exceeds allowed limit of "
                    + maxAllowed + " hrs for " + applicant.getName() + ".");
        }
    }
}

/**
 * OvernightPass: multi-day / overnight outing pass.
 */
class OvernightPass extends GatePass {

    private int nights;

    public OvernightPass() {
        super("GP-OVN-000", new Student(), "Home Visit", 18, 9);
        this.nights = 1;
    }

    public OvernightPass(String passId, Student applicant, String reason,
                         int outHour, int expectedInHour, int nights) {
        super(passId, applicant, reason, outHour, expectedInHour);
        this.nights = (nights < 1) ? 1 : nights;
    }

    public OvernightPass(OvernightPass other) {
        super(other);
        this.nights = other.nights;
    }

    public int getNights() {
        return nights;
    }

    @Override
    public String getPassType() {
        return "OVERNIGHT_PASS";
    }

    // Mathematical operation overridden for overnight duration across nights
    @Override
    public int calculateDuration() {
        return (24 * nights) - outHour + expectedInHour;
    }

    @Override
    public void getValue(BufferedReader br) throws IOException, InvalidPassException {
        super.getValue(br);
        System.out.print("Enter Number of Nights (1-7): ");
        String nightsStr = br.readLine();
        if (nightsStr == null) {
            throw new IOException("Unexpected end of input.");
        }
        this.nights = Integer.parseInt(nightsStr.trim());
    }

    @Override
    public void displayValue() {
        super.displayValue();
        System.out.println("Nights    : " + nights);
    }

    @Override
    public void validateDuration() throws InvalidPassException {
        if (outHour < 0 || outHour > 23 || expectedInHour < 0 || expectedInHour > 23) {
            throw new InvalidPassException("Hours must be between 0 and 23.");
        }
        if (nights < 1 || nights > 7) {
            throw new InvalidPassException("Overnight Pass nights must be between 1 and 7.");
        }
        if (calculateDuration() <= 0) {
            throw new InvalidPassException("Invalid overnight pass duration.");
        }
    }
}
