public final class Picker extends Worker {
    public Picker(String name) {
        super(name);
    }

    @Override
    public String getRole() {
        return "Picker";
    }

    public long getAssemblySeconds(int productIds) {
        return 45L * productIds;
    }
}
