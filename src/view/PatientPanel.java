package view;

import controller.PatientController;
import model.Patient;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class PatientPanel extends JPanel {

    private PatientController controller;
    private JTable table;
    private DefaultTableModel tableModel;

    public PatientPanel(PatientController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("👤 Patient Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        String[] columns = {
                "Patient ID", "First Name", "Last Name",
                "NHS Number", "DOB", "Gender", "Phone", "Email"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("➕ Add");
        JButton editButton = new JButton("✏️ Edit");
        JButton deleteButton = new JButton("🗑️ Delete");
        JButton refreshButton = new JButton("🔄 Refresh");

        addButton.addActionListener(e -> showAddPatientDialog());
        editButton.addActionListener(e -> showEditPatientDialog());
        deleteButton.addActionListener(e -> removeSelectedPatient());
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    /* =====================
       TABLE
       ===================== */

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Patient> patients = controller.listAllPatients();

        for (Patient p : patients) {
            tableModel.addRow(new Object[]{
                    p.getPatientID(),
                    p.getFirstName(),
                    p.getLastName(),
                    p.getNhsNumber(),
                    p.getDateOfBirth(),
                    p.getGender(),
                    p.getPhoneNumber(),
                    p.getEmail()
            });
        }
    }

    /* =====================
       ADD
       ===================== */

    private void showAddPatientDialog() {
        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        JTextField dobField = new JTextField("1990-01-01", 20);
        JTextField nhsField = new JTextField(20);
        JTextField genderField = new JTextField("M", 20);
        JTextField phoneField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField addressField = new JTextField(20);
        JTextField postcodeField = new JTextField(20);
        JTextField emergencyContactField = new JTextField(20);
        JTextField emergencyPhoneField = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(11, 2, 5, 5));
        panel.add(new JLabel("First Name:")); panel.add(firstNameField);
        panel.add(new JLabel("Last Name:")); panel.add(lastNameField);
        panel.add(new JLabel("Date of Birth (YYYY-MM-DD):")); panel.add(dobField);
        panel.add(new JLabel("NHS Number:")); panel.add(nhsField);
        panel.add(new JLabel("Gender (M/F):")); panel.add(genderField);
        panel.add(new JLabel("Phone:")); panel.add(phoneField);
        panel.add(new JLabel("Email:")); panel.add(emailField);
        panel.add(new JLabel("Address:")); panel.add(addressField);
        panel.add(new JLabel("Postcode:")); panel.add(postcodeField);
        panel.add(new JLabel("Emergency Contact:")); panel.add(emergencyContactField);
        panel.add(new JLabel("Emergency Phone:")); panel.add(emergencyPhoneField);

        if (JOptionPane.showConfirmDialog(
                this, panel, "Add New Patient", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            try {
                String patientID = controller.generateNextId();

                Patient patient = new Patient(
                        patientID,
                        firstNameField.getText(),
                        lastNameField.getText(),
                        LocalDate.parse(dobField.getText()),
                        nhsField.getText(),
                        genderField.getText(),
                        phoneField.getText(),
                        emailField.getText(),
                        addressField.getText(),
                        postcodeField.getText(),
                        emergencyContactField.getText(),
                        emergencyPhoneField.getText(),
                        LocalDate.now(),
                        "S001"
                );

                controller.registerPatient(patient);
                refreshTable();

                JOptionPane.showMessageDialog(this, "✅ Patient added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "❌ Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /* =====================
       EDIT
       ===================== */

    private void showEditPatientDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient first");
            return;
        }

        String patientID = (String) tableModel.getValueAt(row, 0);
        Patient patient = controller.findPatientById(patientID);
        if (patient == null) return;

        JTextField phoneField = new JTextField(patient.getPhoneNumber(), 20);
        JTextField emailField = new JTextField(patient.getEmail(), 20);
        JTextField addressField = new JTextField(patient.getAddress(), 20);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Patient ID:"));
        panel.add(new JLabel(patientID));
        panel.add(new JLabel("Phone:")); panel.add(phoneField);
        panel.add(new JLabel("Email:")); panel.add(emailField);
        panel.add(new JLabel("Address:")); panel.add(addressField);

        if (JOptionPane.showConfirmDialog(
                this, panel, "Edit Patient", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            controller.modifyPatientContact(
                    patientID,
                    addressField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );

            refreshTable();
            JOptionPane.showMessageDialog(this, "✅ Patient updated!");
        }
    }

    /* =====================
       DELETE
       ===================== */

    private void removeSelectedPatient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient first");
            return;
        }

        String patientID = (String) tableModel.getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(
                this,
                "Delete patient " + patientID + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {

            controller.removePatientById(patientID);
            refreshTable();
            JOptionPane.showMessageDialog(this, "✅ Patient deleted!");
        }
    }
}
