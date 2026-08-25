package hospitalpatientadmissionsystem;

/**
 * An inpatient has the normal patient information plus ward and bed details.
 */
public class Inpatient extends Patient {

    private String wardNumber;
    private String bedNumber;

    public Inpatient(String patientId, String firstName, String lastName,
                     int age, String gender, String medicalCondition,
                     String wardNumber) {
        super(patientId, firstName, lastName, age, gender,
                medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = "Not assigned";
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setWardNumber(String wardNumber) {
        this.wardNumber = wardNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward: " + wardNumber);
        System.out.println("Bed: " + bedNumber);
    }

    @Override
    public String toString() {
        return super.toString()
                + " | Ward: " + wardNumber
                + " | Bed: " + bedNumber;
    }
}
