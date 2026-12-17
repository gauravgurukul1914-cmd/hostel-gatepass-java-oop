import java.io.BufferedReader;
import java.io.IOException;

/**
 * Warden.java
 * Demonstrates:
 *  - Hierarchical Inheritance: both Student and Warden extend User
 *  - Multiple Inheritance via Interfaces: implements SeniorApprover, FineCalculator
 *  - Hybrid Inheritance: combines class hierarchy (User -> Warden) + interface hierarchy (Approver -> SeniorApprover)
 *  - Default, Parameterized, and Copy constructors
 */
public class Warden extends User implements SeniorApprover, FineCalculator {

    private String designation;

    // Default constructor
    public Warden() {
        super("WRD-001", "Dr. R. Sharma", "Hostel-A");
        this.designation = "Chief Hostel Warden";
    }

    // Parameterized constructor
    public Warden(String userId, String name, String hostel, String designation) {
        super(userId, name, hostel);
        this.designation = (designation == null || designation.trim().isEmpty())
                ? "Hostel Warden"
                : designation.trim();
    }

    // Copy constructor
    public Warden(Warden other) {
        super(other);
        this.designation = other.designation;
    }

    public String getDesignation() {
        return designation;
    }

    @Override
    public void getValue(BufferedReader br) throws IOException {
        super.getValue(br);
        System.out.print("Enter Warden Designation: ");
        String des = br.readLine();
        if (des != null && !des.trim().isEmpty()) {
            this.designation = des.trim();
        }
    }

    @Override
    public void displayValue() {
        super.displayValue();
        System.out.println("Title   : " + designation);
    }

    @Override
    public void displayRoleDetails() {
        System.out.println("Role    : " + designation + " (Approver + SeniorApprover + FineCalculator)");
    }

    // Approver interface method
    @Override
    public void approvePass(GatePass pass) throws InvalidPassException {
        if (pass == null) {
            throw new InvalidPassException("Cannot approve a null gate pass.");
        }
        if (!PassStatus.PENDING.equals(pass.getStatus())) {
            throw new InvalidPassException("Only PENDING passes can be approved. Current status: " + pass.getStatus());
        }
        pass.validateDuration();
        pass.setStatus(PassStatus.APPROVED);
        System.out.println("[Warden " + name + "] Approved Pass " + pass.getPassId());
    }

    // Approver interface method
    @Override
    public void rejectPass(GatePass pass) throws InvalidPassException {
        if (pass == null) {
            throw new InvalidPassException("Cannot reject a null gate pass.");
        }
        if (!PassStatus.PENDING.equals(pass.getStatus())) {
            throw new InvalidPassException("Only PENDING passes can be rejected. Current status: " + pass.getStatus());
        }
        pass.setStatus(PassStatus.REJECTED);
        System.out.println("[Warden " + name + "] Rejected Pass " + pass.getPassId());
    }

    // SeniorApprover interface method (interface inheritance)
    @Override
    public void overrideDecision(GatePass pass, String newStatus) throws InvalidPassException {
        if (pass == null) {
            throw new InvalidPassException("Cannot override a null gate pass.");
        }
        if (!PassStatus.APPROVED.equals(newStatus)
                && !PassStatus.REJECTED.equals(newStatus)
                && !PassStatus.PENDING.equals(newStatus)) {
            throw new InvalidPassException("Invalid override status: " + newStatus);
        }
        if (PassStatus.APPROVED.equals(newStatus)) {
            pass.validateDuration();
        }
        pass.setStatus(newStatus);
        System.out.println("[SeniorApprover " + name + "] Overrode Pass "
                + pass.getPassId() + " status to " + newStatus);
    }

    // FineCalculator functional interface method
    @Override
    public double calculateFine(int lateHours) {
        if (lateHours <= 0) {
            return 0.0;
        }
        return lateHours * PassStatus.FINE_PER_HOUR;
    }
}
