package hospitalpatientadmissionsystem;

/**
 * Represents the hospital's one 20-bed ward as a 4 x 5 two-dimensional array.
 */
public class Ward {

    private static final int ROWS = 4;
    private static final int COLUMNS = 5;
    private static final int TOTAL_BEDS = 20;

    private final String wardNumber;
    private final String[][] beds;
    private final boolean[][] occupied;

    public Ward(String wardNumber) {
        this.wardNumber = wardNumber;
        this.beds = new String[ROWS][COLUMNS];
        this.occupied = new boolean[ROWS][COLUMNS];
        createBeds();
    }

    private void createBeds() {
        int number = 1;

        for (int row = 0; row < beds.length; row++) {
            for (int column = 0; column < beds[row].length; column++) {
                beds[row][column] = String.format("B%02d", number);
                occupied[row][column] = false;
                number++;
            }
        }
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public int getTotalBeds() {
        return TOTAL_BEDS;
    }

    public boolean isValidBed(String bedNumber) {
        return findBedPosition(bedNumber) != null;
    }

    public boolean isAvailable(String bedNumber) {
        int[] position = findBedPosition(bedNumber);
        return position != null && !occupied[position[0]][position[1]];
    }

    public boolean allocateBed(String bedNumber) {
        int[] position = findBedPosition(bedNumber);

        if (position == null || occupied[position[0]][position[1]]) {
            return false;
        }

        occupied[position[0]][position[1]] = true;
        return true;
    }

    public boolean releaseBed(String bedNumber) {
        int[] position = findBedPosition(bedNumber);

        if (position == null || !occupied[position[0]][position[1]]) {
            return false;
        }

        occupied[position[0]][position[1]] = false;
        return true;
    }

    private int[] findBedPosition(String bedNumber) {
        if (bedNumber == null) {
            return null;
        }

        for (int row = 0; row < beds.length; row++) {
            for (int column = 0; column < beds[row].length; column++) {
                if (beds[row][column].equalsIgnoreCase(bedNumber.trim())) {
                    return new int[]{row, column};
                }
            }
        }

        return null;
    }

    public int countOccupiedBeds() {
        int count = 0;

        for (int row = 0; row < occupied.length; row++) {
            for (int column = 0; column < occupied[row].length; column++) {
                if (occupied[row][column]) {
                    count++;
                }
            }
        }

        return count;
    }

    public int countAvailableBeds() {
        return TOTAL_BEDS - countOccupiedBeds();
    }

    public void displayWardLayout() {
        System.out.println("\n========== WARD " + wardNumber + " ==========");
        System.out.println("20 beds arranged in a 4 x 5 layout");

        for (int row = 0; row < beds.length; row++) {
            for (int column = 0; column < beds[row].length; column++) {
                String status = occupied[row][column] ? "Occupied" : "Available";
                System.out.printf("%-20s", beds[row][column] + " (" + status + ")");
            }
            System.out.println();
        }
    }

    public void displayAvailableBeds() {
        System.out.println("\nAvailable beds:");
        boolean found = false;

        for (int row = 0; row < beds.length; row++) {
            for (int column = 0; column < beds[row].length; column++) {
                if (!occupied[row][column]) {
                    System.out.print(beds[row][column] + " ");
                    found = true;
                }
            }
        }

        if (!found) {
            System.out.print("None");
        }
        System.out.println();
    }

    public void displayOccupiedBeds() {
        System.out.println("\nOccupied beds:");
        boolean found = false;

        for (int row = 0; row < beds.length; row++) {
            for (int column = 0; column < beds[row].length; column++) {
                if (occupied[row][column]) {
                    System.out.print(beds[row][column] + " ");
                    found = true;
                }
            }
        }

        if (!found) {
            System.out.print("None");
        }
        System.out.println();
    }
}
