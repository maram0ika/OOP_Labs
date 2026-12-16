public interface Jacket {
    double getPrice();
    String getSeason();
    int getMinimumTemperature();
    void applyDiscount(double discount);
    boolean isSuitableSize(int size);
    boolean isSuitableTemperature(int temperature);
    String describeUpperBodyProtection();
}
