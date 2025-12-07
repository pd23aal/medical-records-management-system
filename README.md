Healthcare Management System – Part 2
===================================

Student: Pranjal Deshmukh  
Module: 6COM2008 – Software Architecture  
Tutor: Dr. John Kanyaru  
University: University of Hertfordshire

---

Overview
--------

This project is a Java-based Healthcare Management System developed for the Part 2 coursework.  
It manages patients, appointments, prescriptions, and referrals using clean software architecture and object-oriented principles.

The system follows the MVC (Model–View–Controller) pattern and uses the Singleton design pattern.  
It is implemented using plain Java and Swing, without databases or external libraries.

---

Architecture and Design Patterns
--------------------------------

MVC Architecture

Model (src/model)  
Contains all business entities:
- Patient
- Doctor (abstract)
- GeneralPractitioner, SpecialistDoctor
- Appointment
- Prescription
- Referral
- MedicalRecord
- Facility, Staff, Nurse, AdminStaff

View (src/view)  
Java Swing GUI components:
- MainFrame
- PatientPanel
- AppointmentPanel
- PrescriptionPanel
- ReferralPanel

Controller (src/controller)  
Business logic and coordination:
- PatientController
- AppointmentController
- PrescriptionController
- ReferralController
- ReferralManager (Singleton)

---

Singleton Pattern – ReferralManager
-----------------------------------

ReferralManager is implemented as a Singleton, ensuring a single instance manages all referrals.

Reasons:
- One centralized referral queue
- Consistent email generation
- Central audit logging
- Prevents duplicate referral processing

Example usage:
ReferralManager manager = ReferralManager.getInstance();

---

Object-Oriented Principles
--------------------------

- Inheritance: Doctor → GeneralPractitioner, SpecialistDoctor
- Composition: Patient contains MedicalRecord
- Aggregation: AdminStaff manages Appointment
- Encapsulation: Private fields with getters and setters

---

Project Structure
-----------------

HealthcareManagementSystem/
├── src/
│   ├── ApplicationLauncher.java
│   ├── model/
│   ├── controller/
│   ├── view/
│   └── util/
├── data/
└── output/

---




How to Run
----------

1. Open IntelliJ IDEA
2. File → Open → select HealthcareManagementSystem
3. Ensure Java SDK 8+ is configured
4. Run src/ApplicationLauncher.java
5. The GUI opens with all system tabs

---

Features Implemented
--------------------

Patients
- Add, edit, delete, view patients
- Auto-generated IDs
- Saved to data/patients.csv

Appointments
- Add, edit, delete, view appointments
- Saved to data/appointments.csv

Prescriptions
- Create, edit, delete, view prescriptions
- Saved to data/prescriptions.csv
- New prescriptions saved to output/new_prescriptions.csv

Referrals (Singleton-based)
- Create, edit, delete referrals
- Generate referral email
- Saved to data/referrals.csv
- Emails saved to output/new_referrals.txt

---

Referral Email Generation
-------------------------

When generating a referral email:
1. Singleton ReferralManager processes the referral
2. A formatted email is created
3. Email is saved to output/new_referrals.txt
4. Action is logged
5. EHR update is simulated

---

Technologies Used
-----------------

- Java 8
- Java Swing
- CSV file storage
- MVC and Singleton patterns
- Java File I/O, LocalDate, LocalTime

---

Known Limitations
-----------------

- CSV files may break if edited during runtime
- No authentication
- Emails are saved as text files
- Limited CSV validation

---

Assignment Deliverables
-----------------------

- All .java source files
- Git commit history screenshot
- Reflective report (400–500 words)
- README documentation
