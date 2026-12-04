// Stores all rides in three BST indexes (Section 2.3). All three refer to the same IRide objects.
//   byId:             ride ID -> ride
//   byPickupLocation: pickup location -> inner BST of the rides from there, keyed by ride ID
//   byPickupTime:     pickup date/time -> inner BST of the rides starting then, keyed by ride ID
public class RideList {

    private BST<Integer, IRide> byId;
    private BST<String, BST<Integer, IRide>> byPickupLocation;
    private BST<IDateTime, BST<Integer, IRide>> byPickupTime;

    public RideList() {
        byId = new BST<Integer, IRide>();
        byPickupLocation = new BST<String, BST<Integer, IRide>>();
        byPickupTime = new BST<IDateTime, BST<Integer, IRide>>();
    }

    // Adds the ride to the three indexes. Returns false if a ride with this ID already exists.
    public boolean addRide(IRide ride) {
        if (ride == null || byId.findKey(ride.getRideId())) {
            return false;
        }

        byId.insert(ride.getRideId(), ride);

        // pickup-location index
        if (byPickupLocation.findKey(ride.getPickupLocation())) {
            byPickupLocation.retrieve().insert(ride.getRideId(), ride);
        } else {
            BST<Integer, IRide> inner = new BST<Integer, IRide>();
            inner.insert(ride.getRideId(), ride);
            byPickupLocation.insert(ride.getPickupLocation(), inner);
        }

        // pickup-time index (the key is the start of the ride's time slot)
        IDateTime pickupTime = ride.getTimeSlot().getStart();
        if (byPickupTime.findKey(pickupTime)) {
            byPickupTime.retrieve().insert(ride.getRideId(), ride);
        } else {
            BST<Integer, IRide> inner = new BST<Integer, IRide>();
            inner.insert(ride.getRideId(), ride);
            byPickupTime.insert(pickupTime, inner);
        }
        return true;
    }

    // Returns null if not found.
    public IRide findById(int rideId) {
        if (byId.findKey(rideId)) {
            return byId.retrieve();
        }
        return null;
    }

    // Removes the ride from the three indexes. If an inner BST becomes empty,
    // its key is removed from the outer BST too.
    public boolean removeRideById(int rideId) {
        IRide ride = findById(rideId);
        if (ride == null) {
            return false;
        }

        byId.removeKey(rideId);

        if (byPickupLocation.findKey(ride.getPickupLocation())) {
            BST<Integer, IRide> inner = byPickupLocation.retrieve();
            inner.removeKey(rideId);
            if (inner.empty()) {
                byPickupLocation.removeKey(ride.getPickupLocation());
            }
        }

        IDateTime pickupTime = ride.getTimeSlot().getStart();
        if (byPickupTime.findKey(pickupTime)) {
            BST<Integer, IRide> inner = byPickupTime.retrieve();
            inner.removeKey(rideId);
            if (inner.empty()) {
                byPickupTime.removeKey(pickupTime);
            }
        }
        return true;
    }

    // Rides from this pickup location, sorted by ride ID (empty list if none).
    public LinkedList<IRide> findByPickupLocation(String pickupLocation) {
        if (pickupLocation != null && byPickupLocation.findKey(pickupLocation)) {
            return byPickupLocation.retrieve().inOrder();
        }
        return new LinkedList<IRide>();
    }

    // All rides alphabetically by pickup location, ties by ride ID.
    // The outer in-order gives the locations alphabetically; each inner in-order gives
    // that location's rides by ID. No sorting is needed.
    public LinkedList<IRide> getAllAlphabetically() {
        return joinInnerTrees(byPickupLocation.inOrder());
    }

    // Rides with from <= pickup date/time <= to, sorted by pickup time, then ride ID.
    public LinkedList<IRide> findByPickupTimeRange(IDateTime from, IDateTime to) {
        if (from == null || to == null) {
            return new LinkedList<IRide>();
        }
        return joinInnerTrees(byPickupTime.rangeSearch(from, to));
    }

    // Puts the rides of every inner BST in the list into one list, in the same order.
    private LinkedList<IRide> joinInnerTrees(LinkedList<BST<Integer, IRide>> innerTrees) {
        LinkedList<IRide> result = new LinkedList<IRide>();
        if (innerTrees.empty()) {
            return result;
        }

        innerTrees.findfirst();
        while (true) {
            LinkedList<IRide> rides = innerTrees.retrieve().inOrder();
            rides.findfirst();
            while (true) {
                result.insert(rides.retrieve());
                if (rides.last()) {
                    break;
                }
                rides.findnext();
            }

            if (innerTrees.last()) {
                break;
            }
            innerTrees.findnext();
        }
        return result;
    }

    // The indexes themselves, used only for their size() and height() (menu option 6).
    public BST<Integer, IRide> getById() {
        return byId;
    }

    public BST<String, BST<Integer, IRide>> getByPickupLocation() {
        return byPickupLocation;
    }

    public BST<IDateTime, BST<Integer, IRide>> getByPickupTime() {
        return byPickupTime;
    }
}
