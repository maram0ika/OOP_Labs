public class WinterJacket extends Clothing implements Jacket {
    private String insulationMaterial;
    private int insulationThickness;
    private boolean hoodAttached;

    public WinterJacket(int size, String color, double price,
                        String insulationMaterial, int insulationThickness,
                        boolean hoodAttached) {
        super(size, color, price);
        setInsulationMaterial(insulationMaterial);
        setInsulationThickness(insulationThickness);
        setHoodAttached(hoodAttached);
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

    public boolean isHoodAttached() {
        return hoodAttached;
    }

    public final void setHoodAttached(boolean hoodAttached) {
        this.hoodAttached = hoodAttached;
    }

    public void attachHood() {
        hoodAttached = true;
    }

    public void detachHood() {
        hoodAttached = false;
    }

    public boolean providesInsulation(int requiredThickness) {
        return requiredThickness > 0 && insulationThickness >= requiredThickness;
    }

    @Override
    public String describeUpperBodyProtection() {
        return String.format("Winter jacket: %s, insulation %d mm, hood: %b",
                insulationMaterial, insulationThickness, hoodAttached);
    }

    @Override
    public String getSeason() {
        return "Winter";
    }

    @Override
    public int getMinimumTemperature() {
        return -20;
    }
}
