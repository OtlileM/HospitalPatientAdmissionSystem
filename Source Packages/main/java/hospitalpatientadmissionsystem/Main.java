package hospitalpatientadmissionsystem;

import java.util.Scanner;

/**
 * Console menu for the MediCare Hospital Patient Admission System.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Hospital hospital = new Hospital();

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("    MEDICARE HOSPITAL PATIENT SYSTEM");
        System.out.println("============================================");

        boolean running = true;

        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        registerPatient();
                        break;
                    case "2":
                        searchPatient();
                        break;
                    case "3":
                        updatePatient();
                        break;
                    case "4":
                        deletePatient();
                        break;
                    case "5":
                        allocateBed();
                        break;
                    case "6":
                        releaseBed();
                        break;
                    case "7":
                        hospital.getWard().displayWardLayout();
                        break;
                    case "8":
                        hospital.getWard().displayAvailableBeds();
                        break;
                    case "9":
                        hospital.getWard().displayOccupiedBeds();
                        break;
                    case "10":
                        hospital.printPatientReport();
                        break;
                    case "11":
                        hospital.printBedReport();
                        break;
                    case "12":
                        sortPatients();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose one of the listed options.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }

        System.out.println("Program closed. Thank you.");
    }

    private static void showMenu() {
        System.out.println("\n------------- MAIN MENU -------------");
        System.out.println("1. Register patient");
        System.out.println("2. Search patient");
        System.out.println("3. Update patient details");
        System.out.println("4. Delete patient");
        System.out.println("5. Allocate bed");
        System.out.println("6. Release bed");
        System.out.println("7. Display ward layout");
        System.out.println("8. Display available beds");
        System.out.println("9. Display occupied beds");
        System.out.println("10. Patient report");
        System.out.println("11. Bed occupancy report");
        System.out.println("12. Sort patients");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void registerPatient() {
        System.out.println("\n--- Register Patient ---");

        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("First name: ");
        String first = scanner.nextLine().trim();

        System.out.print("Last name: ");
        String last = scanner.nextLine().trim();

        int age = readInt("Age: ");

        System.out.print("Gender: ");
        String gender = scanner.nextLine().trim();

        System.out.print("Medical condition: ");
        String condition = scanner.nextLine().trim();

        System.out.println("Patient category:");
        System.out.println("1. Inpatient");
        System.out.println("2. Outpatient");
        System.out.println("3. Emergency");
        int category = readInt("Choose category: ");

        Patient patient;

        if (category == 1) {
            patient = new Inpatient(id, first, last, age, gender, condition,
                    hospital.getWard().getWardNumber());
        } else if (category == 2) {
            patient = new Patient(id, first, last, age, gender, condition,
                    PatientCategory.OUTPATIENT);
        } else if (category == 3) {
            patient = new Patient(id, first, last, age, gender, condition,
                    PatientCategory.EMERGENCY);
        } else {
            System.out.println("Invalid patient category.");
            return;
        }

        if (hospital.registerPatient(patient)) {
            System.out.println("Patient registered successfully.");
        } else {
            System.out.println("Patient could not be registered. Check the details or Patient ID.");
        }
    }

    private static void searchPatient() {
        System.out.print("Enter Patient ID: ");
        Patient patient = hospital.findPatient(scanner.nextLine().trim());

        if (patient == null) {
            System.out.println("Patient not found.");
        } else {
            System.out.println("\nPatient found:");
            patient.displayDetails();
        }
    }

    private static void updatePatient() {
        System.out.print("Enter Patient ID to update: ");
        String id = scanner.nextLine().trim();

        if (hospital.findPatient(id) == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.print("New first name: ");
        String first = scanner.nextLine().trim();

        System.out.print("New last name: ");
        String last = scanner.nextLine().trim();

        int age = readInt("New age: ");

        System.out.print("New gender: ");
        String gender = scanner.nextLine().trim();

        System.out.print("New medical condition: ");
        String condition = scanner.nextLine().trim();

        if (hospital.updatePatient(id, first, last, age, gender, condition)) {
            System.out.println("Patient updated successfully.");
        } else {
            System.out.println("Patient could not be updated. Check the details.");
        }
    }

    private static void deletePatient() {
        System.out.print("Enter Patient ID to delete: ");

        if (hospital.deletePatient(scanner.nextLine().trim())) {
            System.out.println("Patient deleted successfully.");
        } else {
            System.out.println("Patient could not be deleted because the ID was not found.");
        }
    }

    private static void allocateBed() {
        System.out.print("Enter inpatient Patient ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Enter bed number (B01-B20): ");
        String bed = scanner.nextLine().trim();

        if (hospital.allBedsOccupied()) {
            System.out.println("All 20 beds are occupied. No bed is available.");
            return;
        }

        Patient patient = hospital.findPatient(id);
        if (!(patient instanceof Inpatient)) {
            System.out.println("Only an inpatient may be allocated a hospital bed.");
            return;
        }

        if (!hospital.getWard().isValidBed(bed)) {
            System.out.println("That bed number does not exist. Use B01 to B20.");
            return;
        }

        if (!hospital.getWard().isAvailable(bed)) {
            System.out.println("That bed is already occupied.");
            return;
        }

        if (hospital.allocateBed(id, bed)) {
            System.out.println("Bed " + bed.toUpperCase() + " allocated successfully.");
        } else {
            System.out.println("Bed allocation failed.");
        }
    }

    private static void releaseBed() {
        System.out.print("Enter inpatient Patient ID: ");

        if (hospital.releaseBed(scanner.nextLine().trim())) {
            System.out.println("Bed released successfully.");
        } else {
            System.out.println("Bed could not be released.");
        }
    }

    private static void sortPatients() {
        System.out.println("\n1. Sort by surname");
        System.out.println("2. Sort by Patient ID");
        int choice = readInt("Choose: ");

        Patient[] sorted;
        if (choice == 1) {
            sorted = hospital.getSortedPatientsBySurname();
        } else if (choice == 2) {
            sorted = hospital.getSortedPatientsById();
        } else {
            System.out.println("Invalid choice.");
            return;
        }

        System.out.println("\nSorted patients (" + hospital.countArrayItems(sorted) + " records):");
        if (sorted.length == 0) {
            System.out.println("No patients are registered.");
        } else {
            for (Patient patient : sorted) {
                System.out.println(patient);
            }
        }
    }

    private static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
