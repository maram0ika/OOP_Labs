public class SummerClothingFactory implements ClothingFactory {
    private int size;
    private double jacketPrice;
    private double pantsPrice;

    public SummerClothingFactory(int size, double jacketPrice, double pantsPrice) {
        setSize(size);
        setJacketPrice(jacketPrice);
        setPantsPrice(pantsPrice);
    }

    public int getSize() {
        return size;
    }

    public final void setSize(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Size must be positive");
        }
        this.size = size;
    }

    public double getJacketPrice() {
        return jacketPrice;
    }

    public final void setJacketPrice(double jacketPrice) {
        if (!Double.isFinite(jacketPrice) || jacketPrice < 0) {
            throw new IllegalArgumentException("Invalid jacket price");
        }
        this.jacketPrice = jacketPrice;
    }

    public double getPantsPrice() {
        return pantsPrice;
    }

    public final void setPantsPrice(double pantsPrice) {
        if (!Double.isFinite(pantsPrice) || pantsPrice < 0) {
            throw new IllegalArgumentException("Invalid pants price");
        }
        this.pantsPrice = pantsPrice;
    }

    @Override
    public Jacket createJacket() {
        return new SummerJacket(size, "White", jacketPrice, "Cotton", 8, false);
    }

    @Override
    public Pants createPants() {
        return new SummerPants(size, "Beige", pantsPrice, "Linen", 95, 9);
    }

    @Override
    public double estimateOutfitPrice() {
        return jacketPrice + pantsPrice;
    }
}
