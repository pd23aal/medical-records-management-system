package view;

import controller.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private PatientController patientController;
    private AppointmentController appointmentController;
    private PrescriptionController prescriptionController;
    private ReferralController referralController;

    private JTabbedPane tabbedPane;

    public MainFrame() {
        patientController = new PatientController();
        appointmentController = new AppointmentController();
        prescriptionController = new PrescriptionController();
        referralController = new ReferralController();

        loadAllData();

        setTitle("ClinicCare Dashboard");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        /* ========= TOP BAR ========= */
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 144, 255));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("ClinicCare Management System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(exitButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        /* ========= TABS ========= */
        tabbedPane = new JTabbedPane(JTabbedPane.LEFT);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("Patients", new PatientPanel(patientController));
        tabbedPane.addTab("Appointments", new AppointmentPanel(appointmentController, patientController));
        tabbedPane.addTab("Prescriptions", new PrescriptionPanel(prescriptionController, patientController));
        tabbedPane.addTab("Referrals", new ReferralPanel(referralController, patientController));

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void loadAllData() {
        try {
            patientController.initializePatientsFromFile("data/patients.csv");
            appointmentController.initializeAppointmentsFromFile("data/appointments.csv");
            prescriptionController.initializePrescriptionsFromFile("data/prescriptions.csv");
            referralController.initializeReferralsFromFile("data/referrals.csv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading data: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
