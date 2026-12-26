import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public final class DeliveryService {
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private LocalDateTime currentTime;

    public DeliveryService(LocalDateTime currentTime) {
        if (currentTime == null) {
            throw new IllegalArgumentException("Invalid time");
        }
        this.currentTime = currentTime;
    }

    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    public void addWarehouse(Warehouse warehouse) {
        if (warehouse == null) {
            throw new IllegalArgumentException("Warehouse must not be null");
        }
        if (!warehouses.contains(warehouse)) {
            warehouses.add(warehouse);
        }
    }

    public User registerUser(String name, Address address) {
        User user = new User(users.size() + 1, name, address);
        users.add(user);
        return user;
    }

    public void advanceTime(LocalDateTime time) {
        if (time == null || time.isBefore(currentTime)) {
            throw new IllegalArgumentException("Time cannot go backwards");
        }
        currentTime = time;
        for (Warehouse warehouse : warehouses) {
            warehouse.finishShifts(time);
        }
    }

    private OrderPlan choosePlan(Order order) {
        OrderPlan best = null;
        for (Warehouse warehouse : warehouses) {
            OrderPlan plan = warehouse.findPlan(order, currentTime);
            if (plan == null) {
                continue;
            }
            if (best == null
                    || plan.getTotalQuantity() > best.getTotalQuantity()
                    || (plan.getTotalQuantity() == best.getTotalQuantity()
                    && plan.getDeliveryTime().isBefore(best.getDeliveryTime()))) {
                best = plan;
            }
        }
        return best;
    }

    public boolean placeOrder(Order order, Scanner scanner) {
        if (!users.contains(order.getUser()) || !order.isCreated()) {
            throw new IllegalArgumentException("Invalid order");
        }
        OrderPlan plan = choosePlan(order);
        if (plan == null) {
            System.out.println("No warehouse can process this order.");
            order.cancel();
            return false;
        }

        if (!plan.getProducts().equals(order.getRequested())) {
            System.out.println("Some products are unavailable:");
            Map<Product, Integer> available = plan.getProducts();
            for (Map.Entry<Product, Integer> entry : order.getRequested().entrySet()) {
                int missing = entry.getValue() - available.getOrDefault(entry.getKey(), 0);
                if (missing > 0) {
                    System.out.println(entry.getKey() + ": missing " + missing);
                }
            }
            System.out.println("Keep the partial order? (yes/no)");
            if (!scanner.hasNextLine() || !scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                order.cancel();
                return false;
            }
        }

        plan.getWarehouse().acceptOrder(order, plan);
        return true;
    }
}
