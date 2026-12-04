// A rider. Riders are compared by ID.
// Email and home city have no setters: the home city is a key of the riders-by-home-city index.
public class Rider extends Person implements IRider {

    private final String email;
    private final String homeCity;

    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        this.email = email;
        this.homeCity = homeCity;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public String getHomeCity() {
        return homeCity;
    }

    @Override
    public int compareTo(IRider other) {
        return Integer.compare(this.id, other.getId());
    }

    @Override
    public String toString() {
        return "Rider " + super.toString() + ", email: " + email + ", home city: " + homeCity;
    }
}
