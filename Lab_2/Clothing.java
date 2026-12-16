public abstract class Clothing {
    private int size;
    private String color;
    private double price;

    protected Clothing(int size, String color, double price) {
        setSize(size);
        setColor(color);
        setPrice(price);
    }

    public int getSize() {
        return size;
    }

    public final void setSize(int size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public final void setColor(String color) {
        this.color = color;
    }

    public double getPrice() {
        return price;
    }

    public final void setPrice(double price) {
        if (price < 0) {
            this.price = 0;
        }
        this.price = price;
    }

    public void applyDiscount(double discount) {
        setPrice(price * (1 - discount));
    }

    public void increasePrice(double percent) {
        setPrice(price * (1 + percent));
    }

    public boolean isSuitableSize(int size) {
        return this.size == size;
    }

    public abstract String getSeason();

    public abstract int getMinimumTemperature();

    public boolean isSuitableTemperature(int temperature) {
        return temperature >= getMinimumTemperature();
    }

    @Override
    public String toString() {
        return String.format("%s: size=%d, color=%s, price=%.2f",
                getSeason(), size, color, price);
    }
}
