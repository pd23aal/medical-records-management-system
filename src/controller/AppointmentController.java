package controller;

import model.Appointment;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentController {

    private List<Appointment> appointments;

    public AppointmentController() {
        this.appointments = new ArrayList<>();
    }

    /* =====================
       INITIALIZATION
       ===================== */

    public void initializeAppointmentsFromFile(String filePath) {
        List<String[]> data = CSVReader.readCSV(filePath);
        appointments.clear();

        for (int i = 1; i < data.size(); i++) {
            String[] row = data.get(i);
            try {
                Appointment appointment = new Appointment(
                        row[0], row[1], row[2], row[3],
                        LocalDate.parse(row[4]),
                        LocalTime.parse(row[5]),
                        Integer.parseInt(row[6]),
                        row[7], row[8], row[9], row[10],
                        LocalDate.parse(row[11]),
                        LocalDate.parse(row[12])
                );
                appointments.add(appointment);
            } catch (Exception e) {
                System.err.println("Failed to load appointment record: " + e.getMessage());
            }
        }
    }

    /* =====================
       CREATE / UPDATE
       ===================== */

    public boolean createAppointment(Appointment appointment) {
        if (appointment == null) return false;

        appointments.add(appointment);
        appointment.book();
        persistAppointmentsToFile("data/appointments.csv");
        return true;
    }

    public boolean rescheduleAppointment(String appointmentID,
                                         LocalDate newDate,
                                         LocalTime newTime,
                                         String status) {

        Appointment appointment = findAppointmentById(appointmentID);
        if (appointment == null) return false;

        appointment.modify(newDate, newTime);
        appointment.setStatus(status);
        persistAppointmentsToFile("data/appointments.csv");
        return true;
    }

    /* =====================
       DELETE
       ===================== */

    public boolean cancelAppointmentById(String appointmentID) {
        Appointment appointment = findAppointmentById(appointmentID);
        if (appointment == null) return false;

        appointment.cancel();
        boolean removed = appointments.removeIf(
                a -> a.getAppointmentID().equals(appointmentID)
        );

        if (removed) {
            persistAppointmentsToFile("data/appointments.csv");
        }
        return removed;
    }

    /* =====================
       READ
       ===================== */

    public Appointment findAppointmentById(String appointmentID) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID().equals(appointmentID)) {
                return appointment;
            }
        }
        return null;
    }

    public List<Appointment> listAllAppointments() {
        return new ArrayList<>(appointments);
    }

    /* =====================
       PERSISTENCE
       ===================== */

    public void persistAppointmentsToFile(String filePath) {
        List<String[]> data = new ArrayList<>();

        data.add(new String[]{
                "appointment_id", "patient_id", "clinician_id", "facility_id",
                "appointment_date", "appointment_time", "duration_minutes",
                "appointment_type", "status", "reason_for_visit",
                "notes", "created_date", "last_modified"
        });

        for (Appointment a : appointments) {
            data.add(new String[]{
                    a.getAppointmentID(),
                    a.getPatientID(),
                    a.getClinicianID(),
                    a.getFacilityID(),
                    a.getAppointmentDate().toString(),
                    a.getAppointmentTime().toString(),
                    String.valueOf(a.getDurationMinutes()),
                    a.getAppointmentType(),
                    a.getStatus(),
                    a.getReasonForVisit(),
                    a.getNotes(),
                    a.getCreatedDate().toString(),
                    a.getLastModified().toString()
            });
        }

        CSVWriter.writeCSV(filePath, data);
    }

    /* =====================
       UTIL
       ===================== */

    public String generateNextId() {
        int maxId = 0;

        for (Appointment appointment : appointments) {
            String id = appointment.getAppointmentID();
            if (id.startsWith("A")) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    maxId = Math.max(maxId, num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("A%03d", maxId + 1);
    }
}
