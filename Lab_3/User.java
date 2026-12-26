import java.util.Map;

public final class User {
    private final int id;
    private final String name;
    private final Address address;

    public User(int id, String name, Address address) {
        if (id <= 0 || name == null || name.isBlank() || address == null) {
            throw new IllegalArgumentException("Invalid user");
        }
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public Order createOrder(Map<Product, Integer> products) {
        return new Order(this, products);
    }
}
