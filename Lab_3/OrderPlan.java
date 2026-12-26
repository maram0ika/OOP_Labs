import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

final class OrderPlan {
    private final Warehouse warehouse;
    private final Map<Product, Integer> products;
    private final Picker picker;
    private final Courier courier;
    private final LocalDateTime assemblyStart;
    private final LocalDateTime assemblyEnd;
    private final LocalDateTime pickupTime;
    private final LocalDateTime deliveryTime;
    private final LocalDateTime returnTime;

    OrderPlan(Warehouse warehouse, Map<Product, Integer> products, Picker picker, Courier courier,
              LocalDateTime assemblyStart, LocalDateTime assemblyEnd, LocalDateTime pickupTime,
              LocalDateTime deliveryTime, LocalDateTime returnTime) {
        this.warehouse = warehouse;
        this.products = new LinkedHashMap<>(products);
        this.picker = picker;
        this.courier = courier;
        this.assemblyStart = assemblyStart;
        this.assemblyEnd = assemblyEnd;
        this.pickupTime = pickupTime;
        this.deliveryTime = deliveryTime;
        this.returnTime = returnTime;
    }

    Warehouse getWarehouse() { return warehouse; }
    Map<Product, Integer> getProducts() { return new LinkedHashMap<>(products); }
    Picker getPicker() { return picker; }
    Courier getCourier() { return courier; }
    LocalDateTime getAssemblyStart() { return assemblyStart; }
    LocalDateTime getAssemblyEnd() { return assemblyEnd; }
    LocalDateTime getPickupTime() { return pickupTime; }
    LocalDateTime getDeliveryTime() { return deliveryTime; }
    LocalDateTime getReturnTime() { return returnTime; }

    long getTotalQuantity() {
        long quantity = 0;
        for (int count : products.values()) {
            quantity += count;
        }
        return quantity;
    }
}
