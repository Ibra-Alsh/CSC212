// A private ride with exactly one rider.
public class PrivateRide extends Ride implements IPrivateRide {
    private final IRider rider;

    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
            IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    @Override
    public IRider getRider() {
        return rider;
    }

    // A private ride has one rider, so only that rider's ID can match. O(1)
    @Override
    public boolean hasRider(int riderId) {
        return rider != null && rider.getId() == riderId;
    }

    @Override
    public String toString() {
        String riderInfo = (rider == null) ? "none" : rider.getName() + " (ID " + rider.getId() + ")";
        return "Private " + super.toString() + ", rider: " + riderInfo;
    }
}
