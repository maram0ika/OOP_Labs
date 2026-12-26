public final class Address {
    private final int x;
    private final int y;

    public Address(int x, int y) {
        if (x < 1 || x > 100 || y < 1 || y > 100) {
            throw new IllegalArgumentException("Coordinates must be from 1 to 100");
        }
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double distanceTo(Address address) {
        return Math.hypot(x - address.x, y - address.y);
    }

    public long travelSecondsTo(Address address) {
        return (long) Math.ceil(distanceTo(address) * 30);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
