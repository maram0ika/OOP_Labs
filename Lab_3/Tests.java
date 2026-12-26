import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Scanner;

public class Tests {
    private static final Product MILK = new Product(1, "Milk");
    private static final Product BREAD = new Product(2, "Bread");
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 26, 9, 0);

    public static void main(String[] args) {
        if (!Tests.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Run with java -ea Tests");
        }

        testSupplier();
        testDelivery();
        testMultipleWarehouses();
        testPartialOrder();
        testShiftAndFine();
        testClosingTime();
        testValidation();
        System.out.println("All tests passed");
    }

    private static Warehouse warehouse(String name, int x, int y) {
        return new Warehouse(name, new Address(x, y), LocalTime.MIN, LocalTime.MIN);
    }

    private static void supply(Warehouse warehouse, Map<Product, Integer> stock) {
        Supplier supplier = new Supplier("Supplier");
        supplier.addProducts(stock);
        warehouse.orderFromSupplier(supplier, stock);
    }

    private static void staff(Warehouse warehouse, LocalDateTime start, int hours) {
        assert warehouse.startShift(new Picker("Picker"), start, hours);
        assert warehouse.startShift(new Courier("Courier", 0), start, hours);
    }

    private static boolean place(DeliveryService service, Order order, String answer) {
        try (Scanner scanner = new Scanner(answer)) {
            return service.placeOrder(order, scanner);
        }
    }

    private static void testSupplier() {
        Supplier supplier = new Supplier("Supplier");
        supplier.addProducts(Map.of(MILK, 5));
        Warehouse warehouse = warehouse("W", 10, 10);

        Map<Product, Integer> received = warehouse.orderFromSupplier(supplier,
                Map.of(MILK, 8, BREAD, 2));

        assert received.equals(Map.of(MILK, 5));
        assert warehouse.getQuantity(MILK) == 5;
        assert warehouse.getQuantity(BREAD) == 0;
        assert supplier.getQuantity(MILK) == 0;
        warehouse.getStock().clear();
        assert warehouse.getQuantity(MILK) == 5;
    }

    private static void testDelivery() {
        DeliveryService service = new DeliveryService(START);
        Warehouse warehouse = warehouse("W", 10, 10);
        service.addWarehouse(warehouse);
        supply(warehouse, Map.of(MILK, 10, BREAD, 10));
        staff(warehouse, START, 2);
        User user = service.registerUser("User", new Address(13, 14));

        Order first = user.createOrder(Map.of(MILK, 3, BREAD, 1));
        assert place(service, first, "");
        assert first.getAssemblyStart().equals(START);
        assert first.getAssemblyEnd().equals(START.plusSeconds(90));
        assert first.getDeliveryTime().equals(START.plusSeconds(360));
        assert first.getReturnTime().equals(START.plusSeconds(510));
        assert warehouse.getQuantity(MILK) == 7;
        first.getProducts().clear();
        assert first.getProducts().size() == 2;

        Order second = user.createOrder(Map.of(MILK, 1));
        assert place(service, second, "");
        assert second.getAssemblyStart().equals(first.getAssemblyEnd());
        assert second.getPickupTime().equals(first.getReturnTime());
        assert second.getStatus(START) == Order.Status.WAITING;
        assert first.getStatus(START) == Order.Status.ASSEMBLING;
        assert first.getStatus(first.getAssemblyEnd()) == Order.Status.DELIVERING;
        assert first.getStatus(first.getDeliveryTime()) == Order.Status.DELIVERED;
        assert second.getStatus(second.getAssemblyEnd()) == Order.Status.WAITING_FOR_COURIER;
    }

    private static void testMultipleWarehouses() {
        DeliveryService service = new DeliveryService(START);
        Warehouse far = warehouse("Far", 50, 50);
        Warehouse near = warehouse("Near", 12, 12);
        Warehouse closed = new Warehouse("Closed", new Address(13, 14),
                LocalTime.of(8, 0), LocalTime.of(8, 30));
        for (Warehouse warehouse : new Warehouse[]{far, near, closed}) {
            service.addWarehouse(warehouse);
            supply(warehouse, Map.of(MILK, 10));
        }
        staff(far, START, 4);
        staff(near, START, 4);
        staff(closed, START.minusMinutes(35), 4);

        User user = service.registerUser("User", new Address(13, 14));
        Order order = user.createOrder(Map.of(MILK, 1));
        assert place(service, order, "");
        assert order.getWarehouse() == near;
        assert closed.getQuantity(MILK) == 10;
        assert far.getQuantity(MILK) == 10;

        Order largeOrder = user.createOrder(Map.of(MILK, 10));
        assert place(service, largeOrder, "");
        assert largeOrder.getWarehouse() == far;
    }

    private static void testPartialOrder() {
        DeliveryService service = new DeliveryService(START);
        Warehouse warehouse = warehouse("W", 10, 10);
        service.addWarehouse(warehouse);
        supply(warehouse, Map.of(MILK, 2));
        staff(warehouse, START, 2);
        User user = service.registerUser("User", new Address(13, 14));

        Order refusal = user.createOrder(Map.of(MILK, 4, BREAD, 1));
        assert !place(service, refusal, "no\n");
        assert refusal.getStatus(START) == Order.Status.CANCELLED;
        assert warehouse.getQuantity(MILK) == 2;

        Order partial = user.createOrder(Map.of(MILK, 4, BREAD, 1));
        assert place(service, partial, "yes\n");
        assert partial.getProducts().equals(Map.of(MILK, 2));
        assert partial.getAssemblyEnd().equals(START.plusSeconds(45));
        assert warehouse.getQuantity(MILK) == 0;

        Order empty = user.createOrder(Map.of(MILK, 1));
        assert !place(service, empty, "yes\n");
        assert empty.getStatus(START) == Order.Status.CANCELLED;
    }

    private static void testShiftAndFine() {
        DeliveryService service = new DeliveryService(START);
        Warehouse warehouse = warehouse("W", 1, 1);
        service.addWarehouse(warehouse);
        supply(warehouse, Map.of(MILK, 10));

        Picker picker = new Picker("Picker");
        Courier courier = new Courier("Courier", 0);
        Courier absent = new Courier("Absent", 1);

        assert warehouse.startShift(picker, START, 1);
        assert warehouse.startShift(courier, START, 1);
        assert !warehouse.startShift(absent, START, 1);
        assert absent.getBalance() == -300;
        assert !absent.canWork(warehouse, START, START.plusMinutes(1));

        User user = service.registerUser("User", new Address(100, 100));
        Order order = user.createOrder(Map.of(MILK, 1));
        assert !place(service, order, "");
        assert warehouse.getQuantity(MILK) == 10;

        service.advanceTime(START.plusHours(1));
        assert picker.getBalance() == 300;
        assert courier.getBalance() == 300;
        service.advanceTime(START.plusHours(2));
        assert picker.getBalance() == 300;
        assert warehouse.startShift(picker, service.getCurrentTime(), 2);
        service.advanceTime(START.plusHours(4));
        assert picker.getBalance() == 900;
    }

    private static void testClosingTime() {
        DeliveryService service = new DeliveryService(START);
        Warehouse closingSoon = new Warehouse("Soon", new Address(10, 10),
                LocalTime.of(8, 0), LocalTime.of(9, 1));
        service.addWarehouse(closingSoon);
        supply(closingSoon, Map.of(MILK, 10, BREAD, 10));
        staff(closingSoon, START, 2);
        User user = service.registerUser("User", new Address(11, 11));
        assert !place(service, user.createOrder(Map.of(MILK, 1)), "");
        assert closingSoon.getQuantity(MILK) == 10;

        Warehouse overnight = new Warehouse("Night", new Address(10, 10),
                LocalTime.of(22, 0), LocalTime.of(6, 0));
        assert overnight.isOpen(START.withHour(23));
        assert overnight.isOpen(START.withHour(2));
        assert !overnight.isOpen(START.withHour(6));
        assert !overnight.isOpen(START);
    }

    private static void testValidation() {
        try {
            new Address(0, 100);
            assert false;
        } catch (IllegalArgumentException expected) {
            assert true;
        }

        try {
            new User(1, "User", new Address(1, 1)).createOrder(Map.of(MILK, -1));
            assert false;
        } catch (IllegalArgumentException expected) {
            assert true;
        }
    }
}
