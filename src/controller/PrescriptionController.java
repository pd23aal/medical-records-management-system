package controller;

import model.Prescription;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionController {

    private List<Prescription> prescriptions;

    public PrescriptionController() {
        this.prescriptions = new ArrayList<>();
    }

    /* =====================
       INITIALIZATION
       ===================== */

    public void initializePrescriptionsFromFile(String filePath) {
        List<String[]> data = CSVReader.readCSV(filePath);
        prescriptions.clear();

        for (int i = 1; i < data.size(); i++) {
            String[] row = data.get(i);
            try {
                LocalDate collectionDate =
                        (row.length > 14 && !row[14].isEmpty())
                                ? LocalDate.parse(row[14])
                                : null;

                int quantity = parseQuantity(row[9]);

                Prescription prescription = new Prescription(
                        row[0], row[1], row[2], row[3],
                        LocalDate.parse(row[4]),
                        row[5], row[6], row[7],
                        Integer.parseInt(row[8]),
                        quantity,
                        row[10], row[11], row[12],
                        LocalDate.parse(row[13]),
                        collectionDate
                );

                prescriptions.add(prescription);
            } catch (Exception e) {
                System.err.println("Failed to load prescription row " + i + ": " + e.getMessage());
            }
        }
    }

    /* =====================
       CREATE / UPDATE
       ===================== */

    public boolean issuePrescription(Prescription prescription) {
        if (prescription == null) return false;

        prescriptions.add(prescription);
        prescription.issuePrescription();
        persistPrescriptionsToFile("data/prescriptions.csv");
        appendPrescriptionRecord(prescription, "output/new_prescriptions.csv");
        return true;
    }

    public boolean modifyPrescription(String prescriptionID, String status, String notes) {
        Prescription prescription = findPrescriptionById(prescriptionID);
        if (prescription == null) return false;

        prescription.setStatus(status);
        prescription.setNotes(notes);
        persistPrescriptionsToFile("data/prescriptions.csv");
        return true;
    }

    /* =====================
       DELETE
       ===================== */

    public boolean removePrescriptionById(String prescriptionID) {
        boolean removed = prescriptions.removeIf(
                p -> p.getPrescriptionID().equals(prescriptionID)
        );

        if (removed) {
            persistPrescriptionsToFile("data/prescriptions.csv");
        }
        return removed;
    }

    /* =====================
       READ
       ===================== */

    public Prescription findPrescriptionById(String prescriptionID) {
        for (Prescription prescription : prescriptions) {
            if (prescription.getPrescriptionID().equals(prescriptionID)) {
                return prescription;
            }
        }
        return null;
    }

    public List<Prescription> listAllPrescriptions() {
        return new ArrayList<>(prescriptions);
    }

    /* =====================
       PERSISTENCE
       ===================== */

    public void persistPrescriptionsToFile(String filePath) {
        List<String[]> data = new ArrayList<>();

        data.add(new String[]{
                "prescription_id", "patient_id", "clinician_id", "appointment_id",
                "prescription_date", "medication_name", "dosage", "frequency",
                "duration_days", "quantity", "instructions",
                "pharmacy_name", "status", "issue_date", "collection_date"
        });

        for (Prescription p : prescriptions) {
            String collectionDate =
                    (p.getCollectionDate() != null)
                            ? p.getCollectionDate().toString()
                            : "";

            data.add(new String[]{
                    p.getPrescriptionID(),
                    p.getPatientID(),
                    p.getClinicianID(),
                    p.getAppointmentID(),
                    p.getPrescriptionDate().toString(),
                    p.getMedicationName(),
                    p.getDosage(),
                    p.getFrequency(),
                    String.valueOf(p.getDurationDays()),
                    String.valueOf(p.getQuantity()),
                    p.getInstructions(),
                    p.getPharmacyName(),
                    p.getStatus(),
                    p.getIssueDate().toString(),
                    collectionDate
            });
        }

        CSVWriter.writeCSV(filePath, data);
    }

    public void appendPrescriptionRecord(Prescription p, String filePath) {
        List<String[]> newData = new ArrayList<>();

        String collectionDate =
                (p.getCollectionDate() != null)
                        ? p.getCollectionDate().toString()
                        : "";

        newData.add(new String[]{
                p.getPrescriptionID(),
                p.getPatientID(),
                p.getClinicianID(),
                p.getAppointmentID(),
                p.getPrescriptionDate().toString(),
                p.getMedicationName(),
                p.getDosage(),
                p.getFrequency(),
                String.valueOf(p.getDurationDays()),
                String.valueOf(p.getQuantity()),
                p.getInstructions(),
                p.getPharmacyName(),
                p.getStatus(),
                p.getIssueDate().toString(),
                collectionDate
        });

        CSVWriter.appendCSV(filePath, newData);
    }

    /* =====================
       UTIL
       ===================== */

    public String generateNextId() {
        int maxId = 0;

        for (Prescription p : prescriptions) {
            if (p.getPrescriptionID().startsWith("RX")) {
                try {
                    int num = Integer.parseInt(p.getPrescriptionID().substring(2));
                    maxId = Math.max(maxId, num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("RX%03d", maxId + 1);
    }

    private int parseQuantity(String value) {
        try {
            String numeric = value.replaceAll("[^0-9]", "");
            return numeric.isEmpty() ? 0 : Integer.parseInt(numeric);
        } catch (Exception e) {
            return 0;
        }
    }
}
