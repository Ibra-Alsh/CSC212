import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

// Connects the rider list, driver list and ride list, and enforces the system rules:
// unique IDs and plates, existence checks, no overlapping rides, and cascade removal.
// Each list keeps its data in BST indexes (Section 2.3). Each person's schedule and each
// shared ride's participants are BSTs too, and they are updated here.
// Nothing here prints. Every search returns its result so Main can print it.
public class RideSharingSystem implements IRideSharingSystem {
    private RiderList riders;
    private DriverList drivers;
    private RideList rides;
    private int nextRideId; // the system gives each new ride the next ID, starting at 1

    public RideSharingSystem() {
        riders = new RiderList();
        drivers = new DriverList();
        rides = new RideList();
        nextRideId = 1;
    }

    // ---------- loading from CSV ----------

    // each line: riderId,name,email,phoneNumber,homeCity
    // a bad or duplicate line is skipped and the rest are still loaded.
    // returns the number of riders added, or -1 if the file can't be opened.
    @Override
    public int loadRidersFromCSV(String ridersFilePath) {
        if (ridersFilePath == null) {
            return -1;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(ridersFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (addRiderFromLine(line)) {
                    count++;
                }
            }
        } catch (IOException e) {
            return -1;
        }
        return count;
    }

    // each line: driverId,name,phoneNumber,vehiclePlate,vehicleType
    // same rules as loadRidersFromCSV.
    @Override
    public int loadDriversFromCSV(String driversFilePath) {
        if (driversFilePath == null) {
            return -1;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(driversFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (addDriverFromLine(line)) {
                    count++;
                }
            }
        } catch (IOException e) {
            return -1;
        }
        return count;
    }

    // each line: rideType,pickupLocation,pickupDateTime,dropoffDateTime,dropoffLocation,driverId,riderIds
    // rider IDs are separated by ';'. The file gives driverId BEFORE riderIds, but the scheduling
    // methods take the rider ID(s) first. Every line goes through schedulePrivateRide or
    // scheduleSharedRide, so the existence and conflict rules apply to loaded rides too.
    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
        if (ridesFilePath == null) {
            return -1;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(ridesFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length != 7) {
                    continue;
                }

                try {
                    String rideType = fields[0].trim();
                    String pickupLocation = fields[1].trim();
                    ITimeSlot timeSlot = new TimeSlot(parseDateTime(fields[2]), parseDateTime(fields[3]));
                    String dropoffLocation = fields[4].trim();
                    int driverId = Integer.parseInt(fields[5].trim());

                    String[] idParts = fields[6].split(";");
                    int[] riderIds = new int[idParts.length];
                    for (int i = 0; i < idParts.length; i++) {
                        riderIds[i] = Integer.parseInt(idParts[i].trim());
                    }

                    int rideId = -1;
                    if (rideType.equalsIgnoreCase("PRIVATE") && riderIds.length == 1) {
                        rideId = schedulePrivateRide(pickupLocation, dropoffLocation, timeSlot, riderIds[0], driverId);
                    } else if (rideType.equalsIgnoreCase("SHARED")) {
                        rideId = scheduleSharedRide(pickupLocation, dropoffLocation, timeSlot, riderIds, driverId);
                    }

                    if (rideId != -1) {
                        count++;
                    }
                } catch (IllegalArgumentException e) {
                    // bad number, bad date/time or bad time slot: skip this line
                }
            }
        } catch (IOException e) {
            return -1;
        }
        return count;
    }

    // reads one line of the riders file and adds the rider. Returns false if the line is skipped.
    private boolean addRiderFromLine(String line) {
        String[] fields = line.split(",");
        if (fields.length != 5) {
            return false;
        }

        try {
            int id = Integer.parseInt(fields[0].trim());
            IRider rider = new Rider(id, fields[1].trim(), fields[2].trim(), fields[3].trim(), fields[4].trim());
            return addRider(rider);
        } catch (IllegalArgumentException e) {
            // bad ID number or bad phone number
            return false;
        }
    }

    // reads one line of the drivers file and adds the driver. Returns false if the line is skipped.
    private boolean addDriverFromLine(String line) {
        String[] fields = line.split(",");
        if (fields.length != 5) {
            return false;
        }

        try {
            int id = Integer.parseInt(fields[0].trim());
            VehicleType type = VehicleType.valueOf(fields[4].trim());
            IDriver driver = new Driver(id, fields[1].trim(), fields[2].trim(), fields[3].trim(), type);
            return addDriver(driver);
        } catch (IllegalArgumentException e) {
            // bad ID, phone, plate or vehicle type
            return false;
        }
    }

    // turns "MM/DD/YYYY HH:MM" into a DateTime.
    // throws IllegalArgumentException if the text is not in that format or a value is out of range.
    // it is public so Main can use it when the user types a date.
    public static IDateTime parseDateTime(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Date/time is missing");
        }

        String[] dateAndTime = text.trim().split("\\s+");
        if (dateAndTime.length != 2) {
            throw new IllegalArgumentException("Date/time must look like MM/DD/YYYY HH:MM");
        }

        String[] date = dateAndTime[0].split("/");
        String[] time = dateAndTime[1].split(":");
        if (date.length != 3 || time.length != 2) {
            throw new IllegalArgumentException("Date/time must look like MM/DD/YYYY HH:MM");
        }

        int month = Integer.parseInt(date[0]);
        int day = Integer.parseInt(date[1]);
        int year = Integer.parseInt(date[2]);
        int hour = Integer.parseInt(time[0]);
        int minute = Integer.parseInt(time[1]);

        if (month < 1 || month > 12 || day < 1 || day > 31 || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Date/time value out of range: " + text);
        }
        return new DateTime(year, month, day, hour, minute);
    }

    // ---------- bonus: balanced loading ----------

    // The CSV files are sorted by ID, so adding the lines in file order makes the ID index a
    // chain. These methods read all lines into an array, then add the middle line first, then
    // the middle of each half, and so on. Every subtree gets its middle key as root, so the
    // ID index has the smallest possible height. Same return values as the normal load methods.
    public int loadRidersFromCSVBalanced(String ridersFilePath) {
        String[] lines = readAllLines(ridersFilePath);
        if (lines == null) {
            return -1;
        }
        return addRidersMiddleFirst(lines, 0, lines.length - 1);
    }

    public int loadDriversFromCSVBalanced(String driversFilePath) {
        String[] lines = readAllLines(driversFilePath);
        if (lines == null) {
            return -1;
        }
        return addDriversMiddleFirst(lines, 0, lines.length - 1);
    }

    // adds lines[first..last] middle first; returns how many riders were added.
    private int addRidersMiddleFirst(String[] lines, int first, int last) {
        if (first > last) {
            return 0;
        }
        int mid = (first + last) / 2;
        int count = 0;
        if (addRiderFromLine(lines[mid])) {
            count++;
        }
        count += addRidersMiddleFirst(lines, first, mid - 1);
        count += addRidersMiddleFirst(lines, mid + 1, last);
        return count;
    }

    // adds lines[first..last] middle first; returns how many drivers were added.
    private int addDriversMiddleFirst(String[] lines, int first, int last) {
        if (first > last) {
            return 0;
        }
        int mid = (first + last) / 2;
        int count = 0;
        if (addDriverFromLine(lines[mid])) {
            count++;
        }
        count += addDriversMiddleFirst(lines, first, mid - 1);
        count += addDriversMiddleFirst(lines, mid + 1, last);
        return count;
    }

    // reads the file twice: once to count the lines, once to put them in an array.
    // returns null if the file can't be read.
    private String[] readAllLines(String filePath) {
        if (filePath == null) {
            return null;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            while (reader.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            return null;
        }

        String[] lines = new String[count];
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            for (int i = 0; i < count; i++) {
                lines[i] = reader.readLine();
            }
        } catch (IOException e) {
            return null;
        }
        return lines;
    }

    // ---------- riders and drivers ----------

    // fails if the rider is null or the ID is already used.
    @Override
    public boolean addRider(IRider rider) {
        return riders.add(rider);
    }

    // fails if the driver is null, or the ID or vehicle plate is already used.
    @Override
    public boolean addDriver(IDriver driver) {
        return drivers.add(driver);
    }

    @Override
    public IRider searchRiderById(int riderId) {
        return riders.findById(riderId);
    }

    @Override
    public LinkedList<IRider> searchRidersByName(String fullName) {
        return riders.findByName(fullName);
    }

    @Override
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return riders.findByHomeCity(homeCity);
    }

    @Override
    public LinkedList<IRider> getAllRiders() {
        return riders.getAll();
    }

    @Override
    public IDriver searchDriverById(int driverId) {
        return drivers.findById(driverId);
    }

    @Override
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return drivers.findByVehicleType(vehicleType);
    }

    @Override
    public LinkedList<IDriver> getAllDrivers() {
        return drivers.getAll();
    }

    // ---------- removal with cascade ----------

    // private rides of this rider are deleted. On shared rides the rider is taken off,
    // and a shared ride left with no riders is deleted.
    @Override
    public boolean removeRider(int riderId) {
        IRider rider = riders.findById(riderId);
        if (rider == null) {
            return false;
        }

        // walk a copy of the schedule, because the schedule changes inside the loop
        LinkedList<IRide> riderRides = rider.getSchedule().inOrder();
        if (!riderRides.empty()) {
            riderRides.findfirst();
            while (true) {
                IRide ride = riderRides.retrieve();

                if (ride instanceof ISharedRide) {
                    ISharedRide sharedRide = (ISharedRide) ride;
                    sharedRide.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (sharedRide.isEmpty()) {
                        deleteRide(ride);
                    }
                } else {
                    deleteRide(ride);
                }

                if (riderRides.last()) {
                    break;
                }
                riderRides.findnext();
            }
        }

        return riders.removeById(riderId);
    }

    // every ride (private or shared) of this driver is deleted.
    @Override
    public boolean removeDriver(int driverId) {
        IDriver driver = drivers.findById(driverId);
        if (driver == null) {
            return false;
        }

        // walk a copy of the schedule, because deleteRide changes the schedule
        LinkedList<IRide> driverRides = driver.getSchedule().inOrder();
        if (!driverRides.empty()) {
            driverRides.findfirst();
            while (true) {
                deleteRide(driverRides.retrieve());
                if (driverRides.last()) {
                    break;
                }
                driverRides.findnext();
            }
        }

        return drivers.removeById(driverId);
    }

    // ---------- scheduling ----------

    // the rider and driver must exist and neither may have a ride overlapping the time slot.
    // returns the new ride ID, or -1.
    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
            int riderId, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null) {
            return -1;
        }

        IRider rider = riders.findById(riderId);
        IDriver driver = drivers.findById(driverId);
        if (rider == null || driver == null) {
            return -1;
        }

        if (hasConflict(rider, timeSlot) || hasConflict(driver, timeSlot)) {
            return -1;
        }

        IPrivateRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        nextRideId++;

        rides.addRide(ride);
        rider.getSchedule().insert(timeSlot, ride);
        driver.getSchedule().insert(timeSlot, ride);
        return ride.getRideId();
    }

    // needs at least two different riders. Every check runs before anything is changed,
    // so a rejected ride leaves the lists and schedules as they were.
    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
            int[] riderIds, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null) {
            return -1;
        }
        if (riderIds == null || riderIds.length < 2) {
            return -1;
        }

        IDriver driver = drivers.findById(driverId);
        if (driver == null || hasConflict(driver, timeSlot)) {
            return -1;
        }

        IRider[] rideRiders = new IRider[riderIds.length];
        for (int i = 0; i < riderIds.length; i++) {
            // the same rider listed twice
            for (int j = 0; j < i; j++) {
                if (riderIds[j] == riderIds[i]) {
                    return -1;
                }
            }

            IRider rider = riders.findById(riderIds[i]);
            if (rider == null || hasConflict(rider, timeSlot)) {
                return -1;
            }
            rideRiders[i] = rider;
        }

        ISharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, driver);
        nextRideId++;

        for (int i = 0; i < rideRiders.length; i++) {
            ride.addParticipant(rideRiders[i]);
            rideRiders[i].getSchedule().insert(timeSlot, ride);
        }
        rides.addRide(ride);
        driver.getSchedule().insert(timeSlot, ride);
        return ride.getRideId();
    }

    // true if the person already has a ride overlapping this time slot.
    // TimeSlot.compareTo returns 0 when two slots overlap, so this is one BST search.
    private boolean hasConflict(IPerson person, ITimeSlot timeSlot) {
        return person.getSchedule().findKey(timeSlot);
    }

    @Override
    public boolean cancelRide(int rideId) {
        IRide ride = rides.findById(rideId);
        if (ride == null) {
            return false;
        }
        deleteRide(ride);
        return true;
    }

    // removes the ride from the ride indexes and from the schedules of its driver and riders.
    // A schedule never has two overlapping slots, so removeKey(slot) removes exactly this ride.
    private void deleteRide(IRide ride) {
        rides.removeRideById(ride.getRideId());
        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

        if (ride instanceof IPrivateRide) {
            IPrivateRide privateRide = (IPrivateRide) ride;
            privateRide.getRider().getSchedule().removeKey(ride.getTimeSlot());
        } else if (ride instanceof ISharedRide) {
            ISharedRide sharedRide = (ISharedRide) ride;
            LinkedList<IRider> participants = sharedRide.getParticipants();
            if (!participants.empty()) {
                participants.findfirst();
                while (true) {
                    participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                    if (participants.last()) {
                        break;
                    }
                    participants.findnext();
                }
            }
        }
    }

    // ---------- ride searches ----------

    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        return rides.findByPickupLocation(pickupLocation);
    }

    // the riders with this name come from the name index, and their rides from their schedules.
    // A temporary BST keyed by ride ID keeps each ride once and gives them sorted by ride ID.
    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        BST<Integer, IRide> found = new BST<Integer, IRide>();

        LinkedList<IRider> sameName = riders.findByName(riderName);
        if (!sameName.empty()) {
            sameName.findfirst();
            while (true) {
                LinkedList<IRide> schedule = sameName.retrieve().getSchedule().inOrder();
                if (!schedule.empty()) {
                    schedule.findfirst();
                    while (true) {
                        IRide ride = schedule.retrieve();
                        found.insert(ride.getRideId(), ride); // does nothing if the ride is already there
                        if (schedule.last()) {
                            break;
                        }
                        schedule.findnext();
                    }
                }

                if (sameName.last()) {
                    break;
                }
                sameName.findnext();
            }
        }
        return found.inOrder();
    }

    // returns an empty list if there is no ride with this ID or the ride is private.
    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        IRide ride = rides.findById(rideId);
        if (ride instanceof ISharedRide) {
            ISharedRide sharedRide = (ISharedRide) ride;
            return sharedRide.getParticipants();
        }
        return new LinkedList<IRider>();
    }

    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
        return rides.getAllAlphabetically();
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        return rides.findByPickupTimeRange(from, to);
    }

    // drivers of this type (already sorted by ID) that have no ride overlapping the time slot.
    @Override
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> available = new LinkedList<IDriver>();
        if (timeSlot == null) {
            return available;
        }

        LinkedList<IDriver> sameType = drivers.findByVehicleType(vehicleType);
        if (sameType.empty()) {
            return available;
        }

        sameType.findfirst();
        while (true) {
            IDriver driver = sameType.retrieve();
            if (!hasConflict(driver, timeSlot)) {
                available.insert(driver);
            }
            if (sameType.last()) {
                break;
            }
            sameType.findnext();
        }
        return available;
    }

    // ---------- tree statistics ----------

    @Override
    public int nbKeyCompRiderById(int riderId) {
        return riders.getById().nbKeyComp(riderId);
    }

    // for a BST inside a BST, this is the size of the outer BST.
    @Override
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return riders.getById().size();
            case RIDERS_BY_NAME:
                return riders.getByName().size();
            case RIDERS_BY_HOME_CITY:
                return riders.getByHomeCity().size();
            case DRIVERS_BY_ID:
                return drivers.getById().size();
            case DRIVERS_BY_PLATE:
                return drivers.getByPlate().size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return drivers.getByVehicleType().size();
            case RIDES_BY_ID:
                return rides.getById().size();
            case RIDES_BY_PICKUP_LOCATION:
                return rides.getByPickupLocation().size();
            case RIDES_BY_PICKUP_TIME:
                return rides.getByPickupTime().size();
            default:
                return 0;
        }
    }

    // for a BST inside a BST, this is the height of the outer BST.
    @Override
    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return riders.getById().height();
            case RIDERS_BY_NAME:
                return riders.getByName().height();
            case RIDERS_BY_HOME_CITY:
                return riders.getByHomeCity().height();
            case DRIVERS_BY_ID:
                return drivers.getById().height();
            case DRIVERS_BY_PLATE:
                return drivers.getByPlate().height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return drivers.getByVehicleType().height();
            case RIDES_BY_ID:
                return rides.getById().height();
            case RIDES_BY_PICKUP_LOCATION:
                return rides.getByPickupLocation().height();
            case RIDES_BY_PICKUP_TIME:
                return rides.getByPickupTime().height();
            default:
                return 0;
        }
    }
}
