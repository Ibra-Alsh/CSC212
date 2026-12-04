// Stores all drivers in three BST indexes (Section 2.3). All three refer to the same IDriver objects.
//   byId:          driver ID -> driver
//   byPlate:       vehicle plate -> driver
//   byVehicleType: vehicle type -> inner BST of the drivers with that type, keyed by driver ID
public class DriverList {

    private BST<Integer, IDriver> byId;
    private BST<String, IDriver> byPlate;
    private BST<VehicleType, BST<Integer, IDriver>> byVehicleType;

    public DriverList() {
        byId = new BST<Integer, IDriver>();
        byPlate = new BST<String, IDriver>();
        byVehicleType = new BST<VehicleType, BST<Integer, IDriver>>();
    }

    // Adds the driver to the three indexes. Returns false if the ID or the plate already exists
    // (both checked first, so a rejected driver is not left in any index).
    public boolean add(IDriver driver) {
        if (driver == null || byId.findKey(driver.getId()) || byPlate.findKey(driver.getVehiclePlate())) {
            return false;
        }

        byId.insert(driver.getId(), driver);
        byPlate.insert(driver.getVehiclePlate(), driver);

        // vehicle-type index: add to the inner BST of this type, or create it
        if (byVehicleType.findKey(driver.getVehicleType())) {
            byVehicleType.retrieve().insert(driver.getId(), driver);
        } else {
            BST<Integer, IDriver> inner = new BST<Integer, IDriver>();
            inner.insert(driver.getId(), driver);
            byVehicleType.insert(driver.getVehicleType(), inner);
        }
        return true;
    }

    // Returns null if not found.
    public IDriver findById(int driverId) {
        if (byId.findKey(driverId)) {
            return byId.retrieve();
        }
        return null;
    }

    // Drivers of this vehicle type, sorted by ID (empty list if none).
    public LinkedList<IDriver> findByVehicleType(VehicleType vehicleType) {
        if (vehicleType != null && byVehicleType.findKey(vehicleType)) {
            return byVehicleType.retrieve().inOrder();
        }
        return new LinkedList<IDriver>();
    }

    // All drivers sorted by ID.
    public LinkedList<IDriver> getAll() {
        return byId.inOrder();
    }

    // Removes the driver from the three indexes. If the inner BST of the vehicle type
    // becomes empty, the type is removed from the outer BST too.
    public boolean removeById(int driverId) {
        IDriver driver = findById(driverId);
        if (driver == null) {
            return false;
        }

        byId.removeKey(driverId);
        byPlate.removeKey(driver.getVehiclePlate());

        if (byVehicleType.findKey(driver.getVehicleType())) {
            BST<Integer, IDriver> inner = byVehicleType.retrieve();
            inner.removeKey(driverId);
            if (inner.empty()) {
                byVehicleType.removeKey(driver.getVehicleType());
            }
        }
        return true;
    }

    // The indexes themselves, used only for their size() and height() (menu option 6).
    public BST<Integer, IDriver> getById() {
        return byId;
    }

    public BST<String, IDriver> getByPlate() {
        return byPlate;
    }

    public BST<VehicleType, BST<Integer, IDriver>> getByVehicleType() {
        return byVehicleType;
    }
}
