// Fields and behavior shared by riders and drivers.
// The name has no setter: it is a key of the riders-by-name index and must not change.
public abstract class Person implements IPerson {

    protected final int id;
    protected final String name;
    protected String phoneNumber;
    // this person's rides (as a rider or as the driver), keyed by time slot.
    // A schedule never holds two overlapping rides, so slots are unique keys.
    protected final IBST<ITimeSlot, IRide> schedule;

    public Person(int id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber);
        schedule = new BST<ITimeSlot, IRide>();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Throws IllegalArgumentException unless the phone number is exactly 10 digits.
    @Override
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        this.phoneNumber = phoneNumber;
    }

    @Override
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    @Override
    public String toString() {
        return id + ", name: " + name + ", phone: " + phoneNumber;
    }
}
