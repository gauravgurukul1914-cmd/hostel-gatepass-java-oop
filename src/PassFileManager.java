import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * PassFileManager.java
 * Demonstrates:
 *  - File handling with FileWriter/BufferedWriter and FileReader/BufferedReader
 *  - 'synchronized' static methods for thread-safe file access
 *  - Proper resource cleanup inside 'finally' blocks
 *  - BufferedReader.ready(), StringBuilder.length(), and StringBuilder.capacity()
 */
public class PassFileManager {

    public static final String DEFAULT_FILE = "gatepass_records.txt";

    // Synchronized method to save all passes to file
    public static synchronized void savePasses(GatePass[] passes, int count) throws IOException {
        savePasses(passes, count, DEFAULT_FILE);
    }

    public static synchronized void savePasses(GatePass[] passes, int count, String fileName) throws IOException {
        FileWriter fw = null;
        BufferedWriter bw = null;
        try {
            fw = new FileWriter(fileName);
            bw = new BufferedWriter(fw);

            bw.write("# PassID|Type|UserID|Name|Hostel|RollNo|RoomNo|Reason|OutHr|ExpInHr|Duration|Status|LateHrs|Fine");
            bw.newLine();

            for (int i = 0; i < count; i++) {
                if (passes[i] != null) {
                    StringBuilder record = passes[i].buildFileRecord();
                    bw.write(record.toString());
                    bw.newLine();
                }
            }
            bw.flush();
            System.out.println("[FileManager] Saved " + count + " pass record(s) to '" + fileName + "'.");
        } finally {
            // Close BufferedWriter and FileWriter safely in finally block
            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException e) {
                    System.out.println("Warning: Error closing BufferedWriter: " + e.getMessage());
                }
            } else if (fw != null) {
                try {
                    fw.close();
                } catch (IOException e) {
                    System.out.println("Warning: Error closing FileWriter: " + e.getMessage());
                }
            }
        }
    }

    // Synchronized method to read all passes from file using BufferedReader
    public static synchronized void readPasses() throws IOException {
        readPasses(DEFAULT_FILE);
    }

    public static synchronized void readPasses(String fileName) throws IOException {
        FileReader fr = null;
        BufferedReader br = null;
        try {
            fr = new FileReader(fileName);
            br = new BufferedReader(fr);

            System.out.println("[FileManager] BufferedReader.ready() = " + br.ready());

            StringBuilder content = new StringBuilder();
            String line;
            int totalLines = 0;

            while ((line = br.readLine()) != null) {
                totalLines++;
                content.append(line).append("\n");
            }

            System.out.println("\n--- Contents of '" + fileName + "' ---");
            if (totalLines == 0) {
                System.out.println("(File is empty)");
            } else {
                System.out.print(content.toString());
            }
            System.out.println("--- File Read Summary ---");
            System.out.println("Total lines read       : " + totalLines);
            System.out.println("StringBuilder.length() : " + content.length());
            System.out.println("StringBuilder.capacity(): " + content.capacity());
        } finally {
            // Close BufferedReader and FileReader safely in finally block
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    System.out.println("Warning: Error closing BufferedReader: " + e.getMessage());
                }
            } else if (fr != null) {
                try {
                    fr.close();
                } catch (IOException e) {
                    System.out.println("Warning: Error closing FileReader: " + e.getMessage());
                }
            }
        }
    }
}
