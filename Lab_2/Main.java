public class Main {
    private ClothingFactory factory;
    private double budget;
    private int temperature;

    public Main(ClothingFactory factory, double budget, int temperature) {
        setFactory(factory);
        setBudget(budget);
        setTemperature(temperature);
    }

    public ClothingFactory getFactory() {
        return factory;
    }

    public final void setFactory(ClothingFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("Factory must not be null");
        }
        this.factory = factory;
    }

    public double getBudget() {
        return budget;
    }

    public final void setBudget(double budget) {
        if (!Double.isFinite(budget) || budget < 0) {
            throw new IllegalArgumentException("Invalid budget");
        }
        this.budget = budget;
    }

    public int getTemperature() {
        return temperature;
    }

    public final void setTemperature(int temperature) {
        this.temperature = temperature;
    }

    public boolean canAfford(Jacket jacket, Pants pants) {
        return jacket.getPrice() + pants.getPrice() <= budget;
    }

    public boolean isSuitableWeather(Jacket jacket, Pants pants) {
        return jacket.isSuitableTemperature(temperature)
                && pants.isSuitableTemperature(temperature);
    }

    public void showOutfit() {
        Jacket jacket = factory.createJacket();
        Pants pants = factory.createPants();

        System.out.println("=== " + jacket.getSeason() + " outfit ===");
        System.out.println(jacket);
        System.out.println(jacket.describeUpperBodyProtection());
        System.out.println(pants);
        System.out.println(pants.describeLowerBodyProtection());
        System.out.printf("Estimated price: %.2f%n", factory.estimateOutfitPrice());
        System.out.println("Within budget: " + canAfford(jacket, pants));
        System.out.println("Suitable for " + temperature + " C: "
                + isSuitableWeather(jacket, pants));
        System.out.println();
    }

    public static void main(String[] args) {
        Main client = new Main(new SummerClothingFactory(46, 3000, 2000),
                7000, -10);
        client.showOutfit();

        client.setFactory(new WinterClothingFactory(46, 5000, 3500));
        client.showOutfit();
    }
}
