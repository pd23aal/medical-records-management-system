package util;

import java.io.*;
import java.util.List;

public class CSVWriter {

    public static void writeCSV(String filePath, List<String[]> data) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writeRows(writer, data);
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + e.getMessage());
        }
    }

    public static void appendCSV(String filePath, List<String[]> data) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writeRows(writer, data);
        } catch (IOException e) {
            System.err.println("Error appending to CSV: " + e.getMessage());
        }
    }

    /* =====================
       INTERNAL HELPERS
       ===================== */

    private static void writeRows(BufferedWriter writer, List<String[]> data) throws IOException {
        for (String[] row : data) {
            writer.write(formatRow(row));
            writer.newLine();
        }
    }

    private static String formatRow(String[] row) {
        StringBuilder line = new StringBuilder();

        for (int i = 0; i < row.length; i++) {
            String value = row[i];

            if (value.contains(",") || value.contains("\"")) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }

            line.append(value);

            if (i < row.length - 1) {
                line.append(",");
            }
        }
        return line.toString();
    }
}
