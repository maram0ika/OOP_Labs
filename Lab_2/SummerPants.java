public class SummerPants extends Clothing implements Pants {
    private String material;
    private int length;
    private int breathability;

    public SummerPants(int size, String color, double price,
                       String material, int length, int breathability) {
        super(size, color, price);
        setMaterial(material);
        setLength(length);
        setBreathability(breathability);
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

    public int getLength() {
        return length;
    }

    public final void setLength(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        this.length = length;
    }

    public int getBreathability() {
        return breathability;
    }

    public final void setBreathability(int breathability) {
        if (breathability < 0 || breathability > 10) {
            throw new IllegalArgumentException("Breathability must be between 0 and 10");
        }
        this.breathability = breathability;
    }

    public void shorten(int centimeters) {
        if (centimeters <= 0 || centimeters >= length) {
            throw new IllegalArgumentException("Invalid shortening length");
        }
        setLength(length - centimeters);
    }

    public boolean providesVentilation(int requiredLevel) {
        return requiredLevel >= 0 && breathability >= requiredLevel;
    }

    public boolean coversLegLength(int requiredLength) {
        return requiredLength > 0 && length >= requiredLength;
    }

    @Override
    public String describeLowerBodyProtection() {
        return String.format("Summer pants: %s, length %d cm, breathability %d/10",
                material, length, breathability);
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
