package hospitalpatientadmissionsystem;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests required by Feature 5 of the assignment.
 */
public class HospitalTest {

    private Hospital hospital;

    @BeforeEach
    public void setUp() {
        hospital = new Hospital();
    }

    @Test
    public void registerPatient() {
        Patient patient = new Patient("P001", "Lebo", "Mokoena", 20,
                "Female", "Flu", PatientCategory.OUTPATIENT);

        assertTrue(hospital.registerPatient(patient));
        assertNotNull(hospital.findPatient("P001"));
        assertEquals(1, hospital.getPatientCount());
    }

    @Test
    public void searchForPatient() {
        hospital.registerPatient(new Patient("P002", "John", "Smith", 30,
                "Male", "Fever", PatientCategory.EMERGENCY));

        Patient result = hospital.findPatient("P002");

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
    }

    @Test
    public void updatePatientDetails() {
        hospital.registerPatient(new Patient("P003", "Ava", "Naidoo", 21,
                "Female", "Cold", PatientCategory.OUTPATIENT));

        assertTrue(hospital.updatePatient("P003", "Ava", "Naidoo", 22,
                "Female", "Flu"));

        Patient updated = hospital.findPatient("P003");
        assertEquals(22, updated.getAge());
        assertEquals("Flu", updated.getMedicalCondition());
    }

    @Test
    public void deletePatient() {
        hospital.registerPatient(new Patient("P004", "Sam", "Dube", 25,
                "Male", "Injury", PatientCategory.OUTPATIENT));

        assertTrue(hospital.deletePatient("P004"));
        assertNull(hospital.findPatient("P004"));
        assertEquals(0, hospital.getPatientCount());
    }

    @Test
    public void allocateBed() {
        hospital.registerPatient(new Inpatient("P005", "Mia", "Khumalo", 40,
                "Female", "Pneumonia", "Ward 1"));

        assertTrue(hospital.allocateBed("P005", "B01"));

        Inpatient patient = (Inpatient) hospital.findPatient("P005");
        assertEquals("B01", patient.getBedNumber());
        assertEquals(1, hospital.getWard().countOccupiedBeds());
    }

    @Test
    public void releaseBed() {
        hospital.registerPatient(new Inpatient("P006", "Tom", "Pillay", 50,
                "Male", "Back pain", "Ward 1"));

        assertTrue(hospital.allocateBed("P006", "B02"));
        assertTrue(hospital.releaseBed("P006"));

        Inpatient patient = (Inpatient) hospital.findPatient("P006");
        assertEquals("Not assigned", patient.getBedNumber());
        assertEquals(0, hospital.getWard().countOccupiedBeds());
    }

    @Test
    public void preventDuplicatePatientIds() {
        assertTrue(hospital.registerPatient(new Patient("P007", "Ana", "Meyer", 19,
                "Female", "Cold", PatientCategory.OUTPATIENT)));

        assertFalse(hospital.registerPatient(new Patient("P007", "Ben", "Meyer", 19,
                "Male", "Cold", PatientCategory.OUTPATIENT)));
    }

    @Test
    public void preventAllocatingOccupiedBed() {
        hospital.registerPatient(new Inpatient("P008", "Kim", "Botha", 45,
                "Female", "Asthma", "Ward 1"));
        hospital.registerPatient(new Inpatient("P009", "Joe", "Botha", 46,
                "Male", "Asthma", "Ward 1"));

        assertTrue(hospital.allocateBed("P008", "B03"));
        assertFalse(hospital.allocateBed("P009", "B03"));
    }

    @Test
    public void preventBedAllocationWhenAllBedsAreOccupied() {
        for (int i = 1; i <= 20; i++) {
            String id = String.format("P%03d", i);

            hospital.registerPatient(new Inpatient(id, "Test", "Patient" + i,
                    30, "X", "Check", "Ward 1"));

            assertTrue(hospital.allocateBed(id, String.format("B%02d", i)));
        }

        hospital.registerPatient(new Inpatient("P021", "Last", "Patient", 30,
                "X", "Check", "Ward 1"));

        assertTrue(hospital.allBedsOccupied());
        assertFalse(hospital.allocateBed("P021", "B01"));
    }

    @Test
    public void sortPatientsBySurname() {
        hospital.registerPatient(new Patient("P010", "Zola", "Zulu", 20,
                "F", "Cold", PatientCategory.OUTPATIENT));
        hospital.registerPatient(new Patient("P011", "Adam", "Adams", 20,
                "M", "Cold", PatientCategory.OUTPATIENT));

        Patient[] sorted = hospital.getSortedPatientsBySurname();

        assertEquals("Adams", sorted[0].getLastName());
        assertEquals("Zulu", sorted[1].getLastName());
    }

    @Test
    public void sortPatientsById() {
        hospital.registerPatient(new Patient("P100", "A", "One", 20,
                "F", "Cold", PatientCategory.OUTPATIENT));
        hospital.registerPatient(new Patient("P020", "B", "Two", 21,
                "M", "Cold", PatientCategory.OUTPATIENT));

        Patient[] sorted = hospital.getSortedPatientsById();

        assertEquals("P020", sorted[0].getPatientId());
        assertEquals("P100", sorted[1].getPatientId());
    }

    @Test
    public void outpatientCannotReceiveHospitalBed() {
        hospital.registerPatient(new Patient("P030", "Jane", "Nkosi", 28,
                "F", "Cold", PatientCategory.OUTPATIENT));

        assertFalse(hospital.allocateBed("P030", "B04"));
    }

    @Test
    public void invalidBedNumberIsRejected() {
        hospital.registerPatient(new Inpatient("P031", "Neo", "Molefe", 32,
                "M", "Flu", "Ward 1"));

        assertFalse(hospital.allocateBed("P031", "B21"));
        assertEquals(20, hospital.getWard().countAvailableBeds());
    }

    @Test
    public void invalidPatientDetailsAreRejected() {
        Patient patient = new Patient("", "", "", -1,
                "", "", PatientCategory.OUTPATIENT);

        assertFalse(hospital.registerPatient(patient));
    }
}
