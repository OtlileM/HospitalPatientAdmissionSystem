package hospitalpatientadmissionsystem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Main management class for patients and the hospital ward.
 */
public class Hospital {

    private final ArrayList<Patient> patients;
    private final Ward ward;

    public Hospital() {
        patients = new ArrayList<>();
        ward = new Ward("Ward 1");
    }

    public Ward getWard() {
        return ward;
    }

    public int getPatientCount() {
        return patients.size();
    }

    public boolean registerPatient(Patient patient) {
        if (!isValidPatient(patient)) {
            return false;
        }

        if (findPatient(patient.getPatientId()) != null) {
            return false;
        }

        patients.add(patient);
        return true;
    }

    private boolean isValidPatient(Patient patient) {
        if (patient == null) {
            return false;
        }

        if (patient.getPatientId() == null || patient.getPatientId().isBlank()) {
            return false;
        }

        if (patient.getFirstName() == null || patient.getFirstName().isBlank()) {
            return false;
        }

        if (patient.getLastName() == null || patient.getLastName().isBlank()) {
            return false;
        }

        if (patient.getAge() < 0) {
            return false;
        }

        return patient.getCategory() != null;
    }

    public Patient findPatient(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return null;
        }

        for (Patient patient : patients) {
            if (patient.getPatientId().equalsIgnoreCase(patientId.trim())) {
                return patient;
            }
        }

        return null;
    }

    public boolean updatePatient(String patientId, String firstName,
                                 String lastName, int age,
                                 String gender, String condition) {
        Patient patient = findPatient(patientId);

        if (patient == null || firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank() || age < 0) {
            return false;
        }

        patient.setFirstName(firstName.trim());
        patient.setLastName(lastName.trim());
        patient.setAge(age);
        patient.setGender(gender == null ? "" : gender.trim());
        patient.setMedicalCondition(condition == null ? "" : condition.trim());
        return true;
    }

    public boolean deletePatient(String patientId) {
        Patient patient = findPatient(patientId);

        if (patient == null) {
            return false;
        }

        if (patient instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) patient;
            if (!inpatient.getBedNumber().equals("Not assigned")) {
                releaseBed(patientId);
            }
        }

        return patients.remove(patient);
    }

    public boolean allocateBed(String patientId, String bedNumber) {
        Patient patient = findPatient(patientId);

        if (!(patient instanceof Inpatient)) {
            return false;
        }

        Inpatient inpatient = (Inpatient) patient;

        if (!inpatient.getBedNumber().equals("Not assigned")) {
            return false;
        }

        if (ward.countAvailableBeds() == 0) {
            return false;
        }

        if (!ward.allocateBed(bedNumber)) {
            return false;
        }

        inpatient.setBedNumber(bedNumber.trim().toUpperCase());
        return true;
    }

    public boolean releaseBed(String patientId) {
        Patient patient = findPatient(patientId);

        if (!(patient instanceof Inpatient)) {
            return false;
        }

        Inpatient inpatient = (Inpatient) patient;
        String bedNumber = inpatient.getBedNumber();

        if (bedNumber.equals("Not assigned")) {
            return false;
        }

        if (!ward.releaseBed(bedNumber)) {
            return false;
        }

        inpatient.setBedNumber("Not assigned");
        return true;
    }

    public boolean allBedsOccupied() {
        return ward.countOccupiedBeds() == ward.getTotalBeds();
    }

    public Patient[] getSortedPatientsBySurname() {
        Patient[] patientArray = patients.toArray(new Patient[0]);

        Arrays.sort(patientArray,
                Comparator.comparing(Patient::getLastName,
                        String.CASE_INSENSITIVE_ORDER));

        return patientArray;
    }

    public Patient[] getSortedPatientsById() {
        Patient[] patientArray = patients.toArray(new Patient[0]);

        Arrays.sort(patientArray,
                Comparator.comparing(Patient::getPatientId,
                        String.CASE_INSENSITIVE_ORDER));

        return patientArray;
    }

    /**
     * Demonstrates passing an array to a method and using the length field.
     */
    public int countArrayItems(Patient[] patientArray) {
        return patientArray.length;
    }

    public void printPatientReport() {
        System.out.println("\n========== PATIENT REPORT ==========");

        Patient[] sorted = getSortedPatientsBySurname();

        if (sorted.length == 0) {
            System.out.println("No patients are registered.");
            return;
        }

        for (Patient patient : sorted) {
            patient.displayDetails();
            System.out.println("------------------------------------");
        }

        System.out.println("Total registered patients: " + sorted.length);
    }

    public void printBedReport() {
        System.out.println("\n========== BED OCCUPANCY REPORT ==========");

        ward.displayWardLayout();
        ward.displayAvailableBeds();
        ward.displayOccupiedBeds();

        int occupied = ward.countOccupiedBeds();
        int available = ward.countAvailableBeds();
        double percentage = (occupied / (double) ward.getTotalBeds()) * 100;

        System.out.println("Total beds: " + ward.getTotalBeds());
        System.out.println("Occupied beds: " + occupied);
        System.out.println("Available beds: " + available);
        System.out.printf("Ward occupancy: %.1f%%%n", percentage);
    }
}
