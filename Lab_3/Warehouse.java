import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Warehouse {
    private final String name;
    private final Address address;
    private final LocalTime openingTime;
    private final LocalTime closingTime;
    private final Inventory inventory = new Inventory();
    private final List<Worker> workers = new ArrayList<>();

    public Warehouse(String name, Address address, LocalTime openingTime, LocalTime closingTime) {
        if (name == null || name.isBlank() || address == null
                || openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Invalid warehouse");
        }
        this.name = name;
        this.address = address;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public boolean isOpen(LocalDateTime time) {
        LocalTime current = time.toLocalTime();
        if (openingTime.equals(closingTime)) {
            return true;
        }
        if (openingTime.isBefore(closingTime)) {
            return !current.isBefore(openingTime) && current.isBefore(closingTime);
        }
        return !current.isBefore(openingTime) || current.isBefore(closingTime);
    }

    private boolean canProcessUntil(LocalDateTime now, LocalDateTime end) {
        if (!isOpen(now)) {
            return false;
        }
        if (openingTime.equals(closingTime)) {
            return true;
        }
        LocalDate closingDate = now.toLocalDate();
        if (openingTime.isAfter(closingTime) && !now.toLocalTime().isBefore(openingTime)) {
            closingDate = closingDate.plusDays(1);
        }
        return !end.isAfter(LocalDateTime.of(closingDate, closingTime));
    }

    public Map<Product, Integer> orderFromSupplier(Supplier supplier, Map<Product, Integer> request) {
        Map<Product, Integer> delivered = supplier.supply(request);
        if (!delivered.isEmpty()) {
            inventory.add(delivered);
        }
        return delivered;
    }

    public int getQuantity(Product product) {
        return inventory.getQuantity(product);
    }

    public Map<Product, Integer> getStock() {
        return inventory.getStock();
    }

    public boolean startShift(Worker worker, LocalDateTime time, int hours) {
        if (!isOpen(time)) {
            return false;
        }
        boolean arrived = worker.startShift(this, time, hours);
        if (arrived && !workers.contains(worker)) {
            workers.add(worker);
        }
        return arrived;
    }

    public void finishShifts(LocalDateTime time) {
        for (Worker worker : workers) {
            if (worker.getWarehouse() == this) {
                worker.finishShift(time);
            }
        }
    }

    private LocalDateTime later(LocalDateTime first, LocalDateTime second) {
        return first.isAfter(second) ? first : second;
    }

    OrderPlan findPlan(Order order, LocalDateTime time) {
        if (!isOpen(time)) {
            return null;
        }
        Map<Product, Integer> available = inventory.findAvailable(order.getRequested());
        if (available.isEmpty()) {
            return null;
        }

        OrderPlan best = null;
        for (Worker worker : workers) {
            if (!(worker instanceof Picker) || worker.getWarehouse() != this) {
                continue;
            }

            Picker picker = (Picker) worker;
            LocalDateTime assemblyStart = later(time, picker.getBusyUntil());
            LocalDateTime assemblyEnd = assemblyStart.plusSeconds(picker.getAssemblySeconds(available.size()));

            if (!picker.canWork(this, assemblyStart, assemblyEnd)) {
                continue;
            }

            for (Worker employee : workers) {
                if (!(employee instanceof Courier) || employee.getWarehouse() != this) {
                    continue;
                }

                Courier courier = (Courier) employee;
                LocalDateTime pickup = later(assemblyEnd, courier.getBusyUntil());
                Address destination = order.getUser().getAddress();
                LocalDateTime delivery = pickup.plusSeconds(courier.getDeliverySeconds(address, destination));
                LocalDateTime returned = delivery.plusSeconds(courier.getReturnSeconds(address, destination));

                if (!courier.canWork(this, pickup, returned)
                        || !canProcessUntil(time, pickup.plusMinutes(1))) {
                    continue;
                }

                OrderPlan plan = new OrderPlan(this, available, picker, courier,
                        assemblyStart, assemblyEnd, pickup, delivery, returned);
                if (best == null || plan.getDeliveryTime().isBefore(best.getDeliveryTime())) {
                    best = plan;
                }
            }
        }
        return best;
    }

    void acceptOrder(Order order, OrderPlan plan) {
        if (!order.isCreated() || plan.getWarehouse() != this
                || !inventory.findAvailable(plan.getProducts()).equals(plan.getProducts())
                || !plan.getPicker().canWork(this, plan.getAssemblyStart(), plan.getAssemblyEnd())
                || !plan.getCourier().canWork(this, plan.getPickupTime(), plan.getReturnTime())) {
            throw new IllegalStateException("Order plan is no longer available");
        }
        inventory.take(plan.getProducts());
        plan.getPicker().reserve(this, plan.getAssemblyStart(), plan.getAssemblyEnd());
        plan.getCourier().reserve(this, plan.getPickupTime(), plan.getReturnTime());
        order.accept(this, plan.getProducts(), plan.getPicker(), plan.getCourier(),
                plan.getAssemblyStart(), plan.getAssemblyEnd(), plan.getPickupTime(),
                plan.getDeliveryTime(), plan.getReturnTime());
    }

    @Override
    public String toString() {
        return name + " " + address;
    }
}
