import java.util.Map;

public final class Supplier {
    private final String name;
    private final Inventory inventory = new Inventory();

    public Supplier(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid supplier name");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addProducts(Map<Product, Integer> products) {
        inventory.add(products);
    }

    public Map<Product, Integer> supply(Map<Product, Integer> request) {
        return inventory.take(request);
    }

    public int getQuantity(Product product) {
        return inventory.getQuantity(product);
    }
}
