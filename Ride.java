// A ride. Rides are immutable (their fields are keys of the ride indexes) and are
// compared by ride ID.
public abstract class Ride implements IRide {
    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver) {
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    @Override
    public int getRideId() {
        return rideId;
    }

    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }

    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    @Override
    public IDriver getDriver() {
        return driver;
    }

    @Override
    public abstract boolean hasRider(int riderId);

    @Override
    public String toString() {
        return "Ride " + rideId + ": " + pickupLocation + " -> " + dropoffLocation
                + ", " + timeSlot + ", driver: " + driver.getName() + " (ID " + driver.getId() + ")";
    }

    @Override
    public int compareTo(IRide other) {
        return Integer.compare(this.rideId, other.getRideId());
    }
}
