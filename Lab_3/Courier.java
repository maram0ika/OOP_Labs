public final class Courier extends Worker {
    private final double absenceProbability;

    public Courier(String name) {
        this(name, 0.1);
    }

    public Courier(String name, double absenceProbability) {
        super(name);
        if (!Double.isFinite(absenceProbability)
                || absenceProbability < 0 || absenceProbability > 1) {
            throw new IllegalArgumentException("Invalid absence probability");
        }
        this.absenceProbability = absenceProbability;
    }

    @Override
    public String getRole() {
        return "Courier";
    }

    @Override
    protected boolean comesToWork() {
        if (Math.random() < absenceProbability) {
            applyFine(300);
            return false;
        }
        return true;
    }

    public long getDeliverySeconds(Address warehouse, Address customer) {
        return warehouse.travelSecondsTo(customer) + 60 + 60;
    }

    public long getReturnSeconds(Address warehouse, Address customer) {
        return warehouse.travelSecondsTo(customer);
    }
}
