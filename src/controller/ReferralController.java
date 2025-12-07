package controller;

import model.Referral;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReferralController {

    private List<Referral> referrals;

    public ReferralController() {
        this.referrals = new ArrayList<>();
    }

    /* =====================
       INITIALIZATION
       ===================== */

    public void initializeReferralsFromFile(String filePath) {
        List<String[]> data = CSVReader.readCSV(filePath);
        referrals.clear();

        for (int i = 1; i < data.size(); i++) {
            String[] row = data.get(i);
            try {
                Referral referral = new Referral(
                        row[0], row[1], row[2], row[3], row[4], row[5],
                        LocalDate.parse(row[6]), row[7], row[8], row[9],
                        row[10], row[11], row[12], row[13],
                        LocalDate.parse(row[14]), LocalDate.parse(row[15])
                );
                referrals.add(referral);
            } catch (Exception e) {
                System.err.println("Failed to load referral record: " + e.getMessage());
            }
        }
    }

    /* =====================
       CREATE / UPDATE
       ===================== */

    public boolean createReferral(Referral referral) {
        if (referral == null) return false;

        referrals.add(referral);
        referral.sendReferral();
        ReferralManager.getInstance().enqueueReferral(referral);
        persistReferralsToFile("data/referrals.csv");
        return true;
    }


    public boolean modifyReferral(String referralID, String status, String notes) {
        Referral referral = findReferralById(referralID);
        if (referral == null) return false;

        referral.setStatus(status);
        referral.setNotes(notes);
        referral.setLastUpdated(LocalDate.now());
        persistReferralsToFile("data/referrals.csv");
        return true;
    }

    /* =====================
       DELETE
       ===================== */

    public boolean removeReferralById(String referralID) {
        boolean removed = referrals.removeIf(
                r -> r.getReferralID().equals(referralID)
        );

        if (removed) {
            persistReferralsToFile("data/referrals.csv");
        }
        return removed;
    }

    /* =====================
       READ
       ===================== */

    public Referral findReferralById(String referralID) {
        for (Referral referral : referrals) {
            if (referral.getReferralID().equals(referralID)) {
                return referral;
            }
        }
        return null;
    }

    public List<Referral> listAllReferrals() {
        return new ArrayList<>(referrals);
    }

    /* =====================
       PERSISTENCE
       ===================== */

    public void persistReferralsToFile(String filePath) {
        List<String[]> data = new ArrayList<>();

        data.add(new String[]{
                "referral_id", "patient_id",
                "referring_clinician_id", "referred_to_clinician_id",
                "referring_facility_id", "referred_to_facility_id",
                "referral_date", "urgency_level",
                "referral_reason", "clinical_summary",
                "requested_investigations", "status",
                "appointment_id", "notes",
                "created_date", "last_updated"
        });

        for (Referral r : referrals) {
            data.add(new String[]{
                    r.getReferralID(),
                    r.getPatientID(),
                    r.getReferringClinicianID(),
                    r.getReferredToClinicianID(),
                    r.getReferringFacilityID(),
                    r.getReferredToFacilityID(),
                    r.getReferralDate().toString(),
                    r.getUrgencyLevel(),
                    r.getReferralReason(),
                    r.getClinicalSummary(),
                    r.getRequestedInvestigations(),
                    r.getStatus(),
                    r.getAppointmentID(),
                    r.getNotes(),
                    r.getCreatedDate().toString(),
                    r.getLastUpdated().toString()
            });
        }

        CSVWriter.writeCSV(filePath, data);
    }

    /* =====================
       UTIL
       ===================== */

    public String generateNextId() {
        int maxId = 0;

        for (Referral r : referrals) {
            if (r.getReferralID().startsWith("R")) {
                try {
                    int num = Integer.parseInt(r.getReferralID().substring(1));
                    maxId = Math.max(maxId, num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("R%03d", maxId + 1);
    }
}
