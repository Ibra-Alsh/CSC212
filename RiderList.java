// Stores all riders in three BST indexes (Section 2.3). All three refer to the same IRider objects.
//   byId:       rider ID -> rider
//   byName:     name -> inner BST of the riders with that name, keyed by rider ID
//   byHomeCity: city -> inner BST of the riders from that city, keyed by rider ID
public class RiderList {

    private BST<Integer, IRider> byId;
    private BST<String, BST<Integer, IRider>> byName;
    private BST<String, BST<Integer, IRider>> byHomeCity;

    public RiderList() {
        byId = new BST<Integer, IRider>();
        byName = new BST<String, BST<Integer, IRider>>();
        byHomeCity = new BST<String, BST<Integer, IRider>>();
    }

    // Adds the rider to the three indexes. Returns false if the ID already exists
    // (checked first, so a rejected rider is not left in any index).
    public boolean add(IRider rider) {
        if (rider == null || byId.findKey(rider.getId())) {
            return false;
        }

        byId.insert(rider.getId(), rider);

        // name index: add to the inner BST of this name, or create it
        if (byName.findKey(rider.getName())) {
            byName.retrieve().insert(rider.getId(), rider);
        } else {
            BST<Integer, IRider> inner = new BST<Integer, IRider>();
            inner.insert(rider.getId(), rider);
            byName.insert(rider.getName(), inner);
        }

        // home-city index: same steps
        if (byHomeCity.findKey(rider.getHomeCity())) {
            byHomeCity.retrieve().insert(rider.getId(), rider);
        } else {
            BST<Integer, IRider> inner = new BST<Integer, IRider>();
            inner.insert(rider.getId(), rider);
            byHomeCity.insert(rider.getHomeCity(), inner);
        }
        return true;
    }

    // Returns null if not found.
    public IRider findById(int riderId) {
        if (byId.findKey(riderId)) {
            return byId.retrieve();
        }
        return null;
    }

    // Riders with this exact name, sorted by ID (empty list if none).
    public LinkedList<IRider> findByName(String fullName) {
        if (fullName != null && byName.findKey(fullName)) {
            return byName.retrieve().inOrder();
        }
        return new LinkedList<IRider>();
    }

    // Riders from this home city, sorted by ID (empty list if none).
    public LinkedList<IRider> findByHomeCity(String homeCity) {
        if (homeCity != null && byHomeCity.findKey(homeCity)) {
            return byHomeCity.retrieve().inOrder();
        }
        return new LinkedList<IRider>();
    }

    // All riders sorted by ID.
    public LinkedList<IRider> getAll() {
        return byId.inOrder();
    }

    // Removes the rider from the three indexes. If an inner BST becomes empty,
    // its key is removed from the outer BST too.
    public boolean removeById(int riderId) {
        IRider rider = findById(riderId);
        if (rider == null) {
            return false;
        }

        byId.removeKey(riderId);

        if (byName.findKey(rider.getName())) {
            BST<Integer, IRider> inner = byName.retrieve();
            inner.removeKey(riderId);
            if (inner.empty()) {
                byName.removeKey(rider.getName());
            }
        }

        if (byHomeCity.findKey(rider.getHomeCity())) {
            BST<Integer, IRider> inner = byHomeCity.retrieve();
            inner.removeKey(riderId);
            if (inner.empty()) {
                byHomeCity.removeKey(rider.getHomeCity());
            }
        }
        return true;
    }

    // The indexes themselves, used only for their size() and height() (menu option 6).
    public BST<Integer, IRider> getById() {
        return byId;
    }

    public BST<String, BST<Integer, IRider>> getByName() {
        return byName;
    }

    public BST<String, BST<Integer, IRider>> getByHomeCity() {
        return byHomeCity;
    }
}
