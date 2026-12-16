public class SummerJacket extends Clothing implements Jacket {
    private String material;
    private int ventilationLevel;
    private boolean waterResistance;

    public SummerJacket(int size, String color, double price,
                        String material, int ventilationLevel,
                        boolean waterResistance) {
        super(size, color, price);
        setMaterial(material);
        setVentilationLevel(ventilationLevel);
        setWaterResistance(waterResistance);
    }

    public String getMaterial() {
        return material;
    }

    public final void setMaterial(String material) {
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("Invalid material");
        }
        this.material = material;
    }

    public int getVentilationLevel() {
        return ventilationLevel;
    }

    public final void setVentilationLevel(int ventilationLevel) {
        if (ventilationLevel < 0 || ventilationLevel > 10) {
            throw new IllegalArgumentException("Ventilation must be between 0 and 10");
        }
        this.ventilationLevel = ventilationLevel;
    }

    public boolean isWaterResistant() {
        return waterResistance;
    }

    public final void setWaterResistance(boolean waterResistance) {
        this.waterResistance = waterResistance;
    }

    public void adjustVentilation(int change) {
        setVentilationLevel(Math.addExact(ventilationLevel, change));
    }

    public boolean providesVentilation(int requiredLevel) {
        return requiredLevel >= 0 && requiredLevel <= ventilationLevel;
    }

    public boolean protectsFromRain() {
        return waterResistance;
    }

    @Override
    public String describeUpperBodyProtection() {
        return String.format("Summer jacket: %s, ventilation %d/10, rain protection: %b",
                material, ventilationLevel, protectsFromRain());
    }

    @Override
    public String getSeason() {
        return "Summer";
    }

    @Override
    public int getMinimumTemperature() {
        return 15;
    }
}
