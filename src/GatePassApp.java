import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * GatePassApp.java
 * Main terminal-based application for the Hostel Gate Pass Management System.
 * Demonstrates:
 *  - Command-line arguments (args[0] = hostel name, args[1] = max pass array size)
 *  - Console input using ONLY BufferedReader + InputStreamReader(System.in)
 *  - Fixed-size array of GatePass objects
 *  - Bubble Sort (descending by late fine)
 *  - try-catch-finally for InvalidPassException, NumberFormatException, IOException, InterruptedException
 *  - String, StringBuffer, StringBuilder length() and capacity()
 *  - Garbage Collection demo (temp = null; System.gc();)
 *  - Multithreading demo (start, setPriority, isAlive, join)
 */
public class GatePassApp {

    private static int passCounter = 100;

    // Generate sequential pass IDs like GP-101, GP-102...
    private static String nextPassId() {
        passCounter++;
        return "GP-" + passCounter;
    }

    // Manual Bubble Sort (descending order by lateFine)
    public static void sortPassesByFine(GatePass[] passes, int count) {
        for (int i = 0; i < count - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < count - 1 - i; j++) {
                if (passes[j].getLateFine() < passes[j + 1].getLateFine()) {
                    GatePass temp = passes[j];
                    passes[j] = passes[j + 1];
                    passes[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    // Find pass index by ID (case-insensitive)
    private static int findPassIndex(GatePass[] passes, int count, String passId) {
        for (int i = 0; i < count; i++) {
            if (passes[i] != null && passes[i].getPassId().equalsIgnoreCase(passId)) {
                return i;
            }
        }
        return -1;
    }

    // Helper to display brief list of passes for selection
    private static void printPassSummaryList(GatePass[] passes, int count) {
        if (count == 0) {
            System.out.println("No gate passes available.");
            return;
        }
        System.out.println("\nAvailable Gate Passes:");
        for (int i = 0; i < count; i++) {
            GatePass p = passes[i];
            System.out.println("  " + (i + 1) + ". " + p.getPassId()
                    + " | " + p.getPassType()
                    + " | " + p.getApplicant().getName()
                    + " | Status: " + p.getStatus()
                    + " | Fine: Rs. " + p.getLateFine());
        }
    }

    // Helper to instantiate either Student or SeniorStudent (details are read in GatePass.getValue)
    private static Student createStudentShell(BufferedReader br, String defaultHostel, int index)
            throws IOException, NumberFormatException {
        System.out.print("Student Type -> [1] Regular Student  [2] Senior Student: ");
        String typeLine = br.readLine();
        if (typeLine == null) {
            throw new IOException("Unexpected end of input.");
        }
        int sType = Integer.parseInt(typeLine.trim());
        String uid = "STU-" + (200 + index);

        if (sType == 2) {
            return new SeniorStudent(uid, "Senior", defaultHostel, "SR-00", "300", 3);
        } else {
            return new Student(uid, "Student", defaultHostel, "R-00", "100");
        }
    }

    // Pre-load 3 sample passes using Student, SeniorStudent, and copy-constructed Student
    private static int preloadSamplePasses(GatePass[] passes, int maxPasses, String hostelName) {
        int count = 0;

        try {
            if (count < maxPasses) {
                Student s1 = new Student("STU-101", "Aarav Mehta", hostelName, "CS-21", "104");
                DayPass p1 = new DayPass(nextPassId(), s1, "Library & Bank Work", 10, 16);
                p1.validateDuration();
                p1.setStatus(PassStatus.APPROVED);
                p1.checkOut();
                p1.returnPass(18, PassStatus.FINE_PER_HOUR); // 2 hrs late -> Rs. 100.0
                passes[count++] = p1;
            }

            if (count < maxPasses) {
                SeniorStudent s2 = new SeniorStudent("SNR-102", "Priya Nair", hostelName, "CS-09", "312", 4);
                DayPass p2 = new DayPass(nextPassId(), s2, "Final Year Project Seminar", 7, 20); // 13 hrs (valid for SeniorStudent: max 14)
                p2.validateDuration();
                p2.setStatus(PassStatus.APPROVED);
                p2.checkOut();
                p2.returnPass(23, PassStatus.FINE_PER_HOUR); // 3 hrs late -> Rs. 150.0
                passes[count++] = p2;
            }

            if (count < maxPasses) {
                // Copy constructor used for Student
                Student baseStudent = new Student("STU-103", "Rohan Verma", hostelName, "EC-14", "208");
                Student copiedStudent = new Student(baseStudent);
                OvernightPass p3 = new OvernightPass(nextPassId(), copiedStudent, "Weekend Home Visit", 18, 9, 1);
                p3.validateDuration();
                passes[count++] = p3; // Remains PENDING for Warden approval demo
            }
        } catch (InvalidPassException e) {
            System.out.println("Warning during preload: " + e.getMessage());
        }

        return count;
    }

    private static void printMenu(String hostelName, int count, int maxPasses) {
        System.out.println("\n=======================================================");
        System.out.println("   HOSTEL GATE PASS MANAGEMENT SYSTEM (" + hostelName + ")");
        System.out.println("   Loaded Passes: " + count + " / " + maxPasses);
        System.out.println("=======================================================");
        System.out.println(" 1. Add Day Pass");
        System.out.println(" 2. Add Overnight Pass");
        System.out.println(" 3. Approve / Reject Pass (Warden)");
        System.out.println(" 4. Check-Out / Return Pass & Calculate Fine");
        System.out.println(" 5. Display All Passes (String/StringBuffer/StringBuilder)");
        System.out.println(" 6. Sort Passes by Late Fine (Descending - Bubble Sort)");
        System.out.println(" 7. Save Passes to File (BufferedWriter)");
        System.out.println(" 8. Read Passes from File (BufferedReader)");
        System.out.println(" 9. Demo Inheritance, Copy Constructor & Garbage Collection");
        System.out.println("10. Demo Multithreading (AutoSaveThread & NotificationTask)");
        System.out.println(" 0. Exit");
        System.out.print("Enter your choice: ");
    }

    public static void main(String[] args) {
        // Parse command-line arguments: args[0] = hostel name, args[1] = max array size
        String hostelName = (args.length >= 1 && !args[0].trim().isEmpty()) ? args[0].trim() : "Hostel-A";
        int maxPasses = 10;
        if (args.length >= 2) {
            try {
                int parsed = Integer.parseInt(args[1].trim());
                if (parsed >= 3) {
                    maxPasses = parsed;
                } else {
                    System.out.println("Minimum array size is 3; defaulting to 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid max passes argument '" + args[1] + "'; defaulting to 10.");
            }
        }

        GatePass[] passes = new GatePass[maxPasses];
        int passCount = preloadSamplePasses(passes, maxPasses, hostelName);
        Warden warden = new Warden("WRD-01", "Dr. S. Kulkarni", hostelName, "Chief Warden");

        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(System.in));
            boolean running = true;

            while (running) {
                printMenu(hostelName, passCount, maxPasses);
                String choiceStr = br.readLine();
                if (choiceStr == null) {
                    break;
                }

                int choice;
                try {
                    choice = Integer.parseInt(choiceStr.trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number from 0 to 10.");
                    continue;
                }

                switch (choice) {
                    case 1: {
                        if (passCount >= maxPasses) {
                            System.out.println("Pass array is full (" + maxPasses + "). Cannot add more passes.");
                            break;
                        }
                        try {
                            Student st = createStudentShell(br, hostelName, passCount + 1);
                            DayPass dp = new DayPass(nextPassId(), st, "Outing", 9, 17);
                            dp.getValue(br);
                            dp.validateDuration();
                            passes[passCount++] = dp;
                            System.out.println("Day Pass created successfully: " + dp.getPassId());
                        } catch (InvalidPassException e) {
                            System.out.println("Validation Error: " + e.getMessage());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid numeric input: " + e.getMessage());
                        }
                        break;
                    }

                    case 2: {
                        if (passCount >= maxPasses) {
                            System.out.println("Pass array is full (" + maxPasses + "). Cannot add more passes.");
                            break;
                        }
                        try {
                            Student st = createStudentShell(br, hostelName, passCount + 1);
                            OvernightPass op = new OvernightPass(nextPassId(), st, "Home Visit", 18, 9, 1);
                            op.getValue(br);
                            op.validateDuration();
                            passes[passCount++] = op;
                            System.out.println("Overnight Pass created successfully: " + op.getPassId());
                        } catch (InvalidPassException e) {
                            System.out.println("Validation Error: " + e.getMessage());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid numeric input: " + e.getMessage());
                        }
                        break;
                    }

                    case 3: {
                        printPassSummaryList(passes, passCount);
                        if (passCount == 0) {
                            break;
                        }
                        System.out.print("Enter Pass ID (e.g., GP-103): ");
                        String pid = br.readLine().trim();
                        int idx = findPassIndex(passes, passCount, pid);
                        if (idx == -1) {
                            System.out.println("Pass ID not found.");
                            break;
                        }
                        System.out.print("Action -> [1] Approve  [2] Reject  [3] Senior Override: ");
                        try {
                            int act = Integer.parseInt(br.readLine().trim());
                            if (act == 1) {
                                warden.approvePass(passes[idx]);
                            } else if (act == 2) {
                                warden.rejectPass(passes[idx]);
                            } else if (act == 3) {
                                System.out.print("Override status (APPROVED / REJECTED / PENDING): ");
                                String newSt = br.readLine().trim().toUpperCase();
                                warden.overrideDecision(passes[idx], newSt);
                            } else {
                                System.out.println("Invalid action.");
                            }
                        } catch (InvalidPassException e) {
                            System.out.println("Approval Error: " + e.getMessage());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid number entered.");
                        }
                        break;
                    }

                    case 4: {
                        printPassSummaryList(passes, passCount);
                        if (passCount == 0) {
                            break;
                        }
                        System.out.print("Enter Pass ID: ");
                        String pid = br.readLine().trim();
                        int idx = findPassIndex(passes, passCount, pid);
                        if (idx == -1) {
                            System.out.println("Pass ID not found.");
                            break;
                        }
                        System.out.print("Operation -> [1] Check-Out  [2] Return & Calculate Fine: ");
                        try {
                            int op = Integer.parseInt(br.readLine().trim());
                            if (op == 1) {
                                passes[idx].checkOut();
                                System.out.println("Checked out successfully: " + passes[idx].getPassId());
                            } else if (op == 2) {
                                System.out.print("Enter Actual Return Hour (0-23): ");
                                int actualHr = Integer.parseInt(br.readLine().trim());
                                System.out.print("Use default rate Rs." + PassStatus.FINE_PER_HOUR + "/hr? (Y/N): ");
                                String rateChoice = br.readLine().trim();
                                double rate = PassStatus.FINE_PER_HOUR;
                                if ("N".equalsIgnoreCase(rateChoice)) {
                                    System.out.print("Enter Custom Rate per Hour: ");
                                    rate = Double.parseDouble(br.readLine().trim());
                                }
                                passes[idx].returnPass(actualHr, rate);
                                System.out.println("Pass returned! Late Hours: " + passes[idx].getLateHours()
                                        + ", Late Fine: Rs. " + passes[idx].getLateFine());
                            } else {
                                System.out.println("Invalid operation.");
                            }
                        } catch (InvalidPassException e) {
                            System.out.println("Gate Error: " + e.getMessage());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid numeric input.");
                        }
                        break;
                    }

                    case 5: {
                        if (passCount == 0) {
                            System.out.println("No passes to display.");
                            break;
                        }
                        for (int i = 0; i < passCount; i++) {
                            passes[i].displayValue();
                        }
                        // Demonstrate String, StringBuffer, and StringBuilder length() and capacity()
                        GatePass sample = passes[0];
                        String strSummary = sample.getPassId() + " - " + sample.getApplicant().getName();
                        StringBuffer slipBuffer = sample.buildPassSlip();
                        StringBuilder recordBuilder = sample.buildFileRecord();

                        System.out.println("\n--- Sample Pass Slip (StringBuffer) ---");
                        System.out.print(slipBuffer.toString());
                        System.out.println("--- String / StringBuffer / StringBuilder Metrics ---");
                        System.out.println("String (immutable)   -> length(): " + strSummary.length()
                                + " (String has fixed length; no capacity())");
                        System.out.println("StringBuffer (sync)  -> length(): " + slipBuffer.length()
                                + ", capacity(): " + slipBuffer.capacity());
                        System.out.println("StringBuilder (fast) -> length(): " + recordBuilder.length()
                                + ", capacity(): " + recordBuilder.capacity());
                        break;
                    }

                    case 6: {
                        if (passCount == 0) {
                            System.out.println("No passes to sort.");
                            break;
                        }
                        sortPassesByFine(passes, passCount);
                        System.out.println("Passes sorted by Late Fine (Descending):");
                        printPassSummaryList(passes, passCount);
                        break;
                    }

                    case 7: {
                        PassFileManager.savePasses(passes, passCount);
                        break;
                    }

                    case 8: {
                        PassFileManager.readPasses();
                        break;
                    }

                    case 9: {
                        System.out.println("\n--- Demo: Inheritance, Copy Constructor & Garbage Collection ---");
                        // 1. Multilevel & Hierarchical Inheritance
                        Student reg = new Student("STU-901", "Kiran Das", hostelName, "ME-11", "108");
                        SeniorStudent sen = new SeniorStudent("SNR-902", "Neha Roy", hostelName, "CS-02", "401", 4);
                        warden.displayRoleDetails();
                        reg.displayRoleDetails();
                        sen.displayRoleDetails();

                        // 2. Copy Constructor
                        Student copied = new Student(reg);
                        System.out.println("\nCopy-constructed Student from " + reg.getUserId() + ":");
                        copied.displayValue();

                        // 3. FineCalculator functional interface via Warden
                        System.out.println("Warden FineCalculator(3 late hrs) = Rs. " + warden.calculateFine(3));

                        // 4. Garbage Collection demo (null reference + System.gc())
                        GatePass temp = new DayPass("GP-TEMP-999", copied, "Temporary Demo Pass", 10, 14);
                        System.out.println("\nCreated temporary pass " + temp.getPassId() + "; setting reference to null...");
                        temp = null;
                        System.gc();
                        System.out.println("Requested Garbage Collection via System.gc().");
                        break;
                    }

                    case 10: {
                        System.out.println("\n--- Demo: Multithreading (Thread & Runnable) ---");
                        AutoSaveThread autoSaver = new AutoSaveThread("AutoSaveThread-1", passes, passCount);
                        Thread notifier = new Thread(new NotificationTask(passes, passCount), "NotificationTask-1");

                        autoSaver.setPriority(Thread.MAX_PRIORITY);
                        notifier.setPriority(Thread.NORM_PRIORITY);

                        System.out.println("Before start -> AutoSave alive? " + autoSaver.isAlive()
                                + " | Notifier alive? " + notifier.isAlive());

                        autoSaver.start();
                        notifier.start();

                        System.out.println("After start  -> AutoSave alive? " + autoSaver.isAlive()
                                + " | Notifier alive? " + notifier.isAlive());

                        try {
                            autoSaver.join();
                            notifier.join();
                        } catch (InterruptedException e) {
                            System.out.println("Main thread interrupted while waiting: " + e.getMessage());
                        }

                        System.out.println("After join   -> AutoSave alive? " + autoSaver.isAlive()
                                + " | Notifier alive? " + notifier.isAlive());
                        break;
                    }

                    case 0: {
                        running = false;
                        System.out.println("Exiting Hostel Gate Pass Management System. Goodbye!");
                        break;
                    }

                    default:
                        System.out.println("Invalid menu choice. Please select 0-10.");
                }
            }
        } catch (IOException e) {
            System.out.println("I/O Error: " + e.getMessage());
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    System.out.println("Error closing console BufferedReader: " + e.getMessage());
                }
            }
        }
    }
}
