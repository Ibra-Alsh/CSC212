import java.io.File;
import java.util.Scanner;

// Command-line menu of the Ride-Sharing System (Phase 2). All input and output happens here;
// every option is carried out by calling RideSharingSystem methods.
//
// Run "java Main" for the normal program. Run "java Main balanced" for the bonus: riders and
// drivers are loaded middle-first so the rider-ID and driver-ID indexes are balanced.
public class Main {

    public static void main(String[] args) {
        boolean balanced = args.length > 0 && args[0].equalsIgnoreCase("balanced");
        RideSharingSystem system = new RideSharingSystem();

        // load the three files in the required order and report how many records were loaded
        int riders;
        int drivers;
        if (balanced) {
            riders = system.loadRidersFromCSVBalanced(dataFile("riders_100.csv"));
            drivers = system.loadDriversFromCSVBalanced(dataFile("drivers_30.csv"));
        } else {
            riders = system.loadRidersFromCSV(dataFile("riders_100.csv"));
            drivers = system.loadDriversFromCSV(dataFile("drivers_30.csv"));
        }
        int rides = system.loadRidesFromCSV(dataFile("rides_40.csv"));

        if (balanced) {
            System.out.println("(Bonus mode: riders and drivers loaded middle-first.)");
        }
        printLoadResult("riders", "riders_100.csv", riders);
        printLoadResult("drivers", "drivers_30.csv", drivers);
        printLoadResult("rides", "rides_40.csv", rides);

        Scanner scanner = new Scanner(System.in);
        try {
            runMenu(scanner, system);
        } catch (InputClosedException e) {
            System.out.println();
        }
        scanner.close();
    }

    private static void printLoadResult(String what, String fileName, int count) {
        if (count < 0) {
            System.out.println("Could not open " + fileName + ".");
        } else {
            System.out.println("Loaded " + count + " " + what + " from " + fileName + ".");
        }
    }

    // Looks for a data file in the current directory, then in its parent.
    private static String dataFile(String fileName) {
        File here = new File(fileName);
        if (here.isFile()) {
            return here.getPath();
        }
        File parent = new File("..", fileName);
        if (parent.isFile()) {
            return parent.getPath();
        }
        return fileName;
    }

    // ------------------------------------------------------------------ menu

    private static void runMenu(Scanner scanner, RideSharingSystem system) {
        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt(scanner, "Choose an option: ");
            System.out.println();
            switch (option) {
                case 0:
                    running = false;
                    break;
                case 1:
                    printResults(system.getAllRiders());
                    break;
                case 2:
                    searchRiderById(scanner, system);
                    break;
                case 3:
                    printResults(system.searchRidersByHomeCity(readLine(scanner, "Home city: ")));
                    break;
                case 4:
                    printResults(system.getAllRidesAlphabetically());
                    break;
                case 5:
                    showSchedule(scanner, system);
                    break;
                case 6:
                    showIndexStatistics(system);
                    break;
                case 7:
                    addRider(scanner, system);
                    break;
                case 8:
                    IDateTime from = readDateTime(scanner, "From (MM/DD/YYYY HH:MM): ");
                    IDateTime to = readDateTime(scanner, "To   (MM/DD/YYYY HH:MM): ");
                    printResults(system.searchRidesByPickupTimeRange(from, to));
                    break;
                case 9:
                    VehicleType type = readVehicleType(scanner);
                    ITimeSlot slot = readTimeSlot(scanner);
                    printResults(system.findAvailableDrivers(slot, type));
                    break;
                case 10:
                    addRide(scanner, system);
                    break;
                case 11:
                    int rideId = readInt(scanner, "Ride ID: ");
                    if (system.cancelRide(rideId)) {
                        System.out.println("Ride " + rideId + " cancelled successfully.");
                    } else {
                        System.out.println("Failed to cancel: no ride with ID " + rideId + ".");
                    }
                    break;
                case 12:
                    int riderId = readInt(scanner, "Rider ID: ");
                    if (system.removeRider(riderId)) {
                        System.out.println("Rider " + riderId + " removed successfully (their rides were updated).");
                    } else {
                        System.out.println("Failed to remove: no rider with ID " + riderId + ".");
                    }
                    break;
                default:
                    System.out.println("Invalid option. Choose a number from 0 to 12.");
                    break;
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("========== Ride-Sharing System ==========");
        System.out.println("1. List all riders.");
        System.out.println("2. Search for a rider by ID (with number of key comparisons).");
        System.out.println("3. Search for riders by home city.");
        System.out.println("4. List all rides alphabetically by pickup location.");
        System.out.println("5. Show the schedule of a rider or a driver.");
        System.out.println("6. Show the size and height of each index.");
        System.out.println("7. Add a rider.");
        System.out.println("8. List the rides whose pickup time falls in a given range.");
        System.out.println("9. Find the available drivers of a vehicle type for a time slot.");
        System.out.println("10. Add a ride.");
        System.out.println("11. Cancel a ride.");
        System.out.println("12. Remove a rider.");
        System.out.println("0. Exit the program.");
    }

    // --------------------------------------------------------------- options

    // Option 2: the rider (or a not-found message) and the number of key comparisons.
    private static void searchRiderById(Scanner scanner, RideSharingSystem system) {
        int id = readInt(scanner, "Rider ID: ");
        IRider rider = system.searchRiderById(id);
        if (rider != null) {
            System.out.println(rider);
        } else {
            System.out.println("No rider with ID " + id + ".");
        }
        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
    }

    // Option 5: prints the rides of the person's schedule BST, which is in time order.
    private static void showSchedule(Scanner scanner, RideSharingSystem system) {
        String who = readLine(scanner, "Rider or driver (rider/driver): ").toLowerCase();
        while (!who.equals("rider") && !who.equals("driver")) {
            System.out.println("Enter either rider or driver.");
            who = readLine(scanner, "Rider or driver (rider/driver): ").toLowerCase();
        }
        int id = readInt(scanner, "ID: ");
        IPerson person;
        if (who.equals("rider")) {
            person = system.searchRiderById(id);
        } else {
            person = system.searchDriverById(id);
        }
        if (person == null) {
            System.out.println("No " + who + " with ID " + id + ".");
            return;
        }
        System.out.println("Schedule of " + person.getName() + ":");
        printResults(person.getSchedule().inOrder());
    }

    // Option 6: size, height and smallest possible height ceil(log2(n + 1)) of the nine indexes.
    private static void showIndexStatistics(RideSharingSystem system) {
        System.out.println("Index: size, height, smallest possible height");
        IndexName[] indexes = IndexName.values();
        for (int i = 0; i < indexes.length; i++) {
            int size = system.indexSize(indexes[i]);
            int height = system.indexHeight(indexes[i]);
            System.out.println(indexes[i] + ": size " + size + ", height " + height
                    + ", smallest possible height " + minHeight(size));
        }
    }

    // ceil(log2(n + 1)): the smallest h such that a full tree of height h
    // (which has 2^h - 1 nodes) can hold n nodes.
    private static int minHeight(int n) {
        int h = 0;
        int fullTreeNodes = 0;
        while (fullTreeNodes < n) {
            h++;
            fullTreeNodes = fullTreeNodes * 2 + 1;
        }
        return h;
    }

    // Option 7.
    private static void addRider(Scanner scanner, RideSharingSystem system) {
        try {
            int id = readInt(scanner, "Rider ID: ");
            String name = readLine(scanner, "Full name: ");
            String email = readLine(scanner, "Email: ");
            String phoneNumber = readLine(scanner, "Phone number (10 digits): ");
            String homeCity = readLine(scanner, "Home city: ");
            boolean added = system.addRider(new Rider(id, name, email, phoneNumber, homeCity));
            if (added) {
                System.out.println("Rider added successfully.");
            } else {
                System.out.println("Failed to add rider: ID " + id + " already exists.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to add rider: " + e.getMessage());
        }
    }

    // Option 10: private or shared, then the matching scheduling method.
    private static void addRide(Scanner scanner, RideSharingSystem system) {
        String rideType = readLine(scanner, "Ride type (private/shared): ").toLowerCase();
        while (!rideType.equals("private") && !rideType.equals("shared")) {
            System.out.println("Enter either private or shared.");
            rideType = readLine(scanner, "Ride type (private/shared): ").toLowerCase();
        }
        String pickupLocation = readLine(scanner, "Pickup location: ");
        String dropoffLocation = readLine(scanner, "Drop-off location: ");
        ITimeSlot slot = readTimeSlot(scanner);

        int rideId;
        if (rideType.equals("private")) {
            int riderId = readInt(scanner, "Rider ID: ");
            int driverId = readInt(scanner, "Driver ID: ");
            rideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, slot, riderId, driverId);
        } else {
            int[] riderIds = readRiderIds(scanner);
            int driverId = readInt(scanner, "Driver ID: ");
            rideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, slot, riderIds, driverId);
        }

        if (rideId != -1) {
            System.out.println("Ride scheduled successfully. New ride ID: " + rideId);
        } else {
            System.out.println("Failed to schedule the ride (unknown rider/driver, duplicate rider, "
                    + "or a conflict with an existing ride).");
        }
    }

    // ------------------------------------------------------------ input helpers

    // Reads pickup and drop-off date/times until they form a valid slot (start before end).
    private static ITimeSlot readTimeSlot(Scanner scanner) {
        while (true) {
            IDateTime start = readDateTime(scanner, "Pickup date/time (MM/DD/YYYY HH:MM): ");
            IDateTime end = readDateTime(scanner, "Drop-off date/time (MM/DD/YYYY HH:MM): ");
            try {
                return new TimeSlot(start, end);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static int[] readRiderIds(Scanner scanner) {
        while (true) {
            String input = readLine(scanner, "Rider IDs (at least two, separated by commas): ");
            String[] parts = input.split("[,;\\s]+");
            if (parts.length < 2) {
                System.out.println("A shared ride needs at least two rider IDs.");
                continue;
            }
            try {
                int[] riderIds = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    riderIds[i] = Integer.parseInt(parts[i]);
                }
                return riderIds;
            } catch (NumberFormatException e) {
                System.out.println("Enter valid rider IDs separated by commas.");
            }
        }
    }

    private static IDateTime readDateTime(Scanner scanner, String prompt) {
        while (true) {
            String input = readLine(scanner, prompt);
            try {
                return RideSharingSystem.parseDateTime(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid date/time. " + e.getMessage());
            }
        }
    }

    private static VehicleType readVehicleType(Scanner scanner) {
        while (true) {
            String input = readLine(scanner, "Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ").toUpperCase();
            try {
                return VehicleType.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Enter one of the listed vehicle types.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            String input = readLine(scanner, prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    // Prints a list one element per line, or a no-results message.
    private static <T> void printResults(LinkedList<T> results) {
        if (results == null || results.empty()) {
            System.out.println("No results found.");
            return;
        }
        results.findfirst();
        while (true) {
            System.out.println(results.retrieve());
            if (results.last()) {
                break;
            }
            results.findnext();
        }
    }

    // Thrown when standard input ends, so the program exits cleanly instead of crashing.
    private static final class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
