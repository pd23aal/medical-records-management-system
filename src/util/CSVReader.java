package util;

import java.io.*;
import java.util.*;

public class CSVReader {

    public static List<String[]> readCSV(String filePath) {
        List<String[]> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] values = parseLine(line);
                records.add(values);
            }
        } catch (IOException e) {
            System.err.println("Error reading CSV: " + filePath);
        }

        return records;
    }

    /* =====================
       INTERNAL HELPERS
       ===================== */

    private static String[] parseLine(String line) {
        String[] values =
                line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

        for (int i = 0; i < values.length; i++) {
            values[i] = values[i].replaceAll("^\"|\"$", "").trim();
        }

        return values;
    }
}
