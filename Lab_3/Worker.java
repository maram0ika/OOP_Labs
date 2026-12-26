import java.time.Duration;
import java.time.LocalDateTime;

public abstract class Worker {
    private final String name;
    private long balance;
    private Warehouse warehouse;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private LocalDateTime busyUntil;

    protected Worker(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid worker name");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public long getBalance() {
        return balance;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public LocalDateTime getBusyUntil() {
        return busyUntil;
    }

    public abstract String getRole();

    protected boolean comesToWork() {
        return true;
    }

    protected final void applyFine(long fine) {
        balance -= fine;
    }

    final boolean startShift(Warehouse warehouse, LocalDateTime time, int hours) {
        if (warehouse == null || time == null || hours <= 0) {
            throw new IllegalArgumentException("Invalid shift");
        }
        finishShift(time);
        if (this.warehouse != null) {
            throw new IllegalStateException("Previous shift has not ended");
        }
        if (!comesToWork()) {
            return false;
        }
        this.warehouse = warehouse;
        shiftStart = time;
        shiftEnd = time.plusHours(hours);
        busyUntil = time;
        return true;
    }

    public boolean canWork(Warehouse warehouse, LocalDateTime start, LocalDateTime end) {
        return this.warehouse == warehouse && busyUntil != null
                && !start.isBefore(shiftStart)
                && !start.isBefore(busyUntil)
                && !end.isBefore(start)
                && !end.isAfter(shiftEnd);
    }

    final void reserve(Warehouse warehouse, LocalDateTime start, LocalDateTime end) {
        if (!canWork(warehouse, start, end)) {
            throw new IllegalStateException("Worker is not available");
        }
        busyUntil = end;
    }

    public void finishShift(LocalDateTime time) {
        if (warehouse != null && !time.isBefore(shiftEnd)) {
            balance += Duration.between(shiftStart, shiftEnd).toHours() * 300;
            warehouse = null;
            shiftStart = null;
            shiftEnd = null;
            busyUntil = null;
        }
    }

    @Override
    public String toString() {
        return getRole() + ": " + name;
    }
}
