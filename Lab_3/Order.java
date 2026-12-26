import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Order {
    public enum Status {
        CREATED, WAITING, ASSEMBLING, WAITING_FOR_COURIER, DELIVERING, DELIVERED, CANCELLED
    }

    private final User user;
    private final Map<Product, Integer> requested;
    private Map<Product, Integer> products = new LinkedHashMap<>();
    private Warehouse warehouse;
    private Picker picker;
    private Courier courier;
    private LocalDateTime assemblyStart;
    private LocalDateTime assemblyEnd;
    private LocalDateTime pickupTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime returnTime;
    private boolean cancelled;

    public Order(User user, Map<Product, Integer> products) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        Inventory.validate(products);
        this.user = user;
        this.requested = new LinkedHashMap<>(products);
    }

    public User getUser() {
        return user;
    }

    public Map<Product, Integer> getRequested() {
        return new LinkedHashMap<>(requested);
    }

    public Map<Product, Integer> getProducts() {
        return new LinkedHashMap<>(products);
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public LocalDateTime getAssemblyStart() {
        return assemblyStart;
    }

    public LocalDateTime getAssemblyEnd() {
        return assemblyEnd;
    }

    public LocalDateTime getPickupTime() {
        return pickupTime;
    }

    public LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public boolean isCreated() {
        return warehouse == null && !cancelled;
    }

    public Status getStatus(LocalDateTime time) {
        if (cancelled) {
            return Status.CANCELLED;
        }
        if (warehouse == null) {
            return Status.CREATED;
        }
        if (time.isBefore(assemblyStart)) {
            return Status.WAITING;
        }
        if (time.isBefore(assemblyEnd)) {
            return Status.ASSEMBLING;
        }
        if (time.isBefore(pickupTime)) {
            return Status.WAITING_FOR_COURIER;
        }
        if (time.isBefore(deliveryTime)) {
            return Status.DELIVERING;
        }
        return Status.DELIVERED;
    }

    void accept(Warehouse warehouse, Map<Product, Integer> products, Picker picker,
                Courier courier, LocalDateTime assemblyStart, LocalDateTime assemblyEnd,
                LocalDateTime pickupTime, LocalDateTime deliveryTime, LocalDateTime returnTime) {
        if (!isCreated()) {
            throw new IllegalStateException("Order has already been processed");
        }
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

    public void cancel() {
        if (!isCreated()) {
            throw new IllegalStateException("Only a new order may be cancelled");
        }
        cancelled = true;
    }

    @Override
    public String toString() {
        return "Order for " + user.getName() + ": " + products;
    }
}
