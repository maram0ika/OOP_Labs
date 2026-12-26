import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LocalDateTime start = LocalDateTime.of(2026, 12, 26, 9, 0);
        DeliveryService service = new DeliveryService(start);

        Product milk = new Product(1, "Milk");
        Product bread = new Product(2, "Bread");
        Product apples = new Product(3, "Apples");

        Supplier supplier = new Supplier("Food supplier");
        supplier.addProducts(Map.of(milk, 15, bread, 20, apples, 10));

        Warehouse first = new Warehouse("Central", new Address(10, 10),
                LocalTime.of(8, 0), LocalTime.of(22, 0));
        Warehouse second = new Warehouse("North", new Address(40, 40),
                LocalTime.of(8, 0), LocalTime.of(22, 0));

        service.addWarehouse(first);
        service.addWarehouse(second);

        System.out.println("=== Stock replenishment ===");
        System.out.println(first.orderFromSupplier(supplier, Map.of(milk, 10, bread, 10, apples, 20)));
        System.out.println(second.orderFromSupplier(supplier, Map.of(milk, 10, bread, 10)));

        Picker picker1 = new Picker("Anna");
        Picker picker2 = new Picker("Ivan");
        Courier courier1 = new Courier("Max", 0);
        Courier courier2 = new Courier("Alex", 0);
        Courier absentCourier = new Courier("Oleg", 1);

        first.startShift(picker1, service.getCurrentTime(), 4);
        first.startShift(courier1, service.getCurrentTime(), 4);
        second.startShift(picker2, service.getCurrentTime(), 4);
        second.startShift(courier2, service.getCurrentTime(), 4);

        System.out.println("Absent courier arrived: "
                + first.startShift(absentCourier, service.getCurrentTime(), 4));
        System.out.println("Absent courier balance: " + absentCourier.getBalance() + " rub");

        User user = service.registerUser("Sonya", new Address(13, 14));

        Scanner scanner = args.length > 0 && args[0].equals("--interactive")
                ? new Scanner(System.in) : new Scanner("yes\nno\n");

        System.out.println("\n=== Complete order ===");
        Order firstOrder = user.createOrder(Map.of(milk, 2, bread, 1));
        if (service.placeOrder(firstOrder, scanner)) {
            printOrder(firstOrder);
        }

        System.out.println("\n=== Partial order ===");
        Order secondOrder = user.createOrder(Map.of(milk, 100, bread, 1));
        if (service.placeOrder(secondOrder, scanner)) {
            printOrder(secondOrder);
        } else {
            System.out.println("Order cancelled");
        }

        System.out.println("\n=== Refusal ===");
        Order thirdOrder = user.createOrder(Map.of(bread, 100));
        if (service.placeOrder(thirdOrder, scanner)) {
            printOrder(thirdOrder);
        } else {
            System.out.println("Order cancelled");
        }

        System.out.println("\n=== Delivery ===");
        if (firstOrder.getDeliveryTime() != null) {
            service.advanceTime(firstOrder.getDeliveryTime());
            System.out.println(firstOrder.getStatus(service.getCurrentTime()));
            System.out.println("Courier returns at: " + firstOrder.getReturnTime());
        }

        service.advanceTime(start.plusHours(4));
        System.out.println("\n=== Salary ===");
        System.out.println(picker1 + ": " + picker1.getBalance() + " rub");
        System.out.println(courier1 + ": " + courier1.getBalance() + " rub");

        scanner.close();
    }

    private static void printOrder(Order order) {
        System.out.println(order);
        System.out.println("Warehouse: " + order.getWarehouse());
        System.out.println("Picker: " + order.getPicker());
        System.out.println("Courier: " + order.getCourier());
        System.out.println("Assembly starts: " + order.getAssemblyStart());
        System.out.println("Assembly ends: " + order.getAssemblyEnd());
        System.out.println("Pickup: " + order.getPickupTime());
        System.out.println("Expected delivery: " + order.getDeliveryTime());
        System.out.println("Courier returns: " + order.getReturnTime());
    }
}
