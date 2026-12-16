public class WinterPants extends Clothing implements Pants {
    private String insulationMaterial;
    private int insulationThickness;
    private boolean waterResistance;

    public WinterPants(int size, String color, double price,
                       String insulationMaterial, int insulationThickness,
                       boolean waterResistance) {
        super(size, color, price);
        setInsulationMaterial(insulationMaterial);
        setInsulationThickness(insulationThickness);
        setWaterResistance(waterResistance);
    }

    public String getInsulationMaterial() {
        return insulationMaterial;
    }

    public final void setInsulationMaterial(String insulationMaterial) {
        if (insulationMaterial == null || insulationMaterial.isBlank()) {
            throw new IllegalArgumentException("Invalid insulation material");
        }
        this.insulationMaterial = insulationMaterial;
    }

    public int getInsulationThickness() {
        return insulationThickness;
    }

    public final void setInsulationThickness(int insulationThickness) {
        if (insulationThickness <= 0) {
            throw new IllegalArgumentException("Insulation thickness must be positive");
        }
        this.insulationThickness = insulationThickness;
    }

    public boolean isWaterResistant() {
        return waterResistance;
    }

    public final void setWaterResistance(boolean waterResistance) {
        this.waterResistance = waterResistance;
    }

    public void increaseInsulation(int extraThickness) {
        if (extraThickness <= 0) {
            throw new IllegalArgumentException("Extra thickness must be positive");
        }
        setInsulationThickness(Math.addExact(insulationThickness, extraThickness));
    }

    public boolean providesInsulation(int requiredThickness) {
        return requiredThickness > 0 && insulationThickness >= requiredThickness;
    }

    public boolean protectsFromRain() {
        return waterResistance;
    }

    @Override
    public String describeLowerBodyProtection() {
        return String.format("Winter pants: %s, insulation %d mm, rain protection: %b",
                insulationMaterial, insulationThickness, protectsFromRain());
    }

    @Override
    public String getSeason() {
        return "Winter";
    }

    @Override
    public int getMinimumTemperature() {
        return -15;
    }
}
