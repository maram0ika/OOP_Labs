import java.util.LinkedHashMap;
import java.util.Map;

public final class Inventory {
    private final Map<Product, Integer> stock = new LinkedHashMap<>();

    public static void validate(Map<Product, Integer> products) {
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Product list must not be empty");
        }
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Invalid product quantity");
            }
        }
    }

    public int getQuantity(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public Map<Product, Integer> getStock() {
        return new LinkedHashMap<>(stock);
    }

    public void add(Map<Product, Integer> products) {
        validate(products);
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            stock.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    public Map<Product, Integer> findAvailable(Map<Product, Integer> request) {
        validate(request);
        Map<Product, Integer> available = new LinkedHashMap<>();
        for (Map.Entry<Product, Integer> entry : request.entrySet()) {
            int quantity = Math.min(entry.getValue(), getQuantity(entry.getKey()));
            if (quantity > 0) {
                available.put(entry.getKey(), quantity);
            }
        }
        return available;
    }

    public Map<Product, Integer> take(Map<Product, Integer> request) {
        Map<Product, Integer> available = findAvailable(request);
        for (Map.Entry<Product, Integer> entry : available.entrySet()) {
            int quantity = getQuantity(entry.getKey()) - entry.getValue();
            if (quantity == 0) {
                stock.remove(entry.getKey());
            } else {
                stock.put(entry.getKey(), quantity);
            }
        }
        return available;
    }
}
