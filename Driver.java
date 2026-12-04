// A driver. Drivers are compared by ID.
// Plate and vehicle type have no setters: they are keys of the drivers-by-plate and
// drivers-by-vehicle-type indexes and must not change.
public class Driver extends Person implements IDriver {

    private final String vehiclePlate;
    private final VehicleType vehicleType;

    // Throws IllegalArgumentException if the plate is not 3 uppercase letters followed by
    // 4 digits, if the vehicle type is missing, or if the phone number is invalid.
    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
        super(id, name, phoneNumber);
        if (vehiclePlate == null || !vehiclePlate.matches("[A-Z]{3}[0-9]{4}")) {
            throw new IllegalArgumentException("Vehicle plate must be 3 uppercase letters followed by 4 digits.");
        }
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type is missing.");
        }
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    @Override
    public String getVehiclePlate() {
        return vehiclePlate;
    }

    @Override
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    @Override
    public int compareTo(IDriver other) {
        if (this.getId() < other.getId()) {
            return -1;
        } else if (this.getId() > other.getId()) {
            return 1;
        } else {
            return 0;
        }
    }

    @Override
    public String toString() {
        return "Driver " + super.toString() + ", plate: " + vehiclePlate + ", vehicle: " + vehicleType;
    }
}
