// A shared ride: several riders with the same driver.
// The participants are stored in a BST keyed by rider ID (p = number of participants).
public class SharedRide extends Ride implements ISharedRide {
    private final IBST<Integer, IRider> participants;

    // The ride starts with no riders; RideSharingSystem adds them with addParticipant.
    public SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
            IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // The participants sorted by rider ID (in-order traversal). O(p)
    @Override
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Returns false if the rider is null or already a participant. O(h)
    @Override
    public boolean addParticipant(IRider rider) {
        if (rider == null) {
            return false;
        }
        return participants.insert(rider.getId(), rider);
    }

    // Returns false if no participant has this ID. O(h)
    @Override
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // O(1)
    @Override
    public boolean isEmpty() {
        return participants.empty();
    }

    // O(h)
    @Override
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    @Override
    public String toString() {
        String names = "";
        LinkedList<IRider> list = participants.inOrder();
        if (!list.empty()) {
            list.findfirst();
            while (true) {
                IRider rider = list.retrieve();
                names += rider.getName() + " (ID " + rider.getId() + ")";
                if (list.last()) {
                    break;
                }
                names += "; ";
                list.findnext();
            }
        }
        return "Shared " + super.toString() + ", riders: [" + names + "]";
    }
}
