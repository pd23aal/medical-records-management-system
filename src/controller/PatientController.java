package controller;

import model.Patient;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientController {

    private List<Patient> patients;

    public PatientController() {
        this.patients = new ArrayList<>();
    }

    /* =====================
       INITIALIZATION
       ===================== */

    public void initializePatientsFromFile(String filePath) {
        List<String[]> data = CSVReader.readCSV(filePath);
        patients.clear();

        for (int i = 1; i < data.size(); i++) {
            String[] row = data.get(i);
            try {
                Patient patient = new Patient(
                        row[0],
                        row[1],
                        row[2],
                        LocalDate.parse(row[3]),
                        row[4],
                        row[5],
                        row[6],
                        row[7],
                        row[8],
                        row[9],
                        row[10],
                        row[11],
                        LocalDate.parse(row[12]),
                        row[13]
                );
                patients.add(patient);
            } catch (Exception e) {
                System.err.println("Failed to load patient record: " + e.getMessage());
            }
        }
    }

    /* =====================
       CREATE / UPDATE
       ===================== */

    public boolean registerPatient(Patient patient) {
        if (patient == null) return false;

        patients.add(patient);
        patient.register();
        persistPatientsToFile("data/patients.csv");
        return true;
    }

    public boolean modifyPatientContact(String patientID, String address, String phone, String email) {
        Patient patient = findPatientById(patientID);
        if (patient == null) return false;

        patient.updateDetails(address, phone, email);
        persistPatientsToFile("data/patients.csv");
        return true;
    }

    /* =====================
       DELETE
       ===================== */

    public boolean removePatientById(String patientID) {
        boolean removed = patients.removeIf(
                p -> p.getPatientID().equals(patientID)
        );

        if (removed) {
            persistPatientsToFile("data/patients.csv");
        }
        return removed;
    }

    /* =====================
       READ
       ===================== */

    public Patient findPatientById(String patientID) {
        for (Patient patient : patients) {
            if (patient.getPatientID().equals(patientID)) {
                return patient;
            }
        }
        return null;
    }

    public List<Patient> listAllPatients() {
        return new ArrayList<>(patients);
    }

    public List<Patient> searchPatientsByName(String name) {
        List<Patient> results = new ArrayList<>();
        String term = name.toLowerCase();

        for (Patient patient : patients) {
            if (patient.getFirstName().toLowerCase().contains(term) ||
                    patient.getLastName().toLowerCase().contains(term)) {
                results.add(patient);
            }
        }
        return results;
    }

    /* =====================
       PERSISTENCE
       ===================== */

    public void persistPatientsToFile(String filePath) {
        List<String[]> data = new ArrayList<>();

        data.add(new String[]{
                "patient_id", "first_name", "last_name", "date_of_birth",
                "nhs_number", "gender", "phone_number", "email",
                "address", "postcode", "emergency_contact_name",
                "emergency_contact_phone", "registration_date", "gp_surgery_id"
        });

        for (Patient p : patients) {
            data.add(new String[]{
                    p.getPatientID(),
                    p.getFirstName(),
                    p.getLastName(),
                    p.getDateOfBirth().toString(),
                    p.getNhsNumber(),
                    p.getGender(),
                    p.getPhoneNumber(),
                    p.getEmail(),
                    p.getAddress(),
                    p.getPostcode(),
                    p.getEmergencyContactName(),
                    p.getEmergencyContactPhone(),
                    p.getRegistrationDate().toString(),
                    p.getGpSurgeryID()
            });
        }

        CSVWriter.writeCSV(filePath, data);
    }

    /* =====================
       UTIL
       ===================== */

    public String generateNextId() {
        int maxId = 0;

        for (Patient patient : patients) {
            String id = patient.getPatientID();
            if (id.startsWith("P")) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    maxId = Math.max(maxId, num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("P%03d", maxId + 1);
    }
}
