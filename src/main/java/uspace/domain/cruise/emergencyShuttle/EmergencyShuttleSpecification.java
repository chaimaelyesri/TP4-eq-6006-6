package uspace.domain.cruise.emergencyShuttle;

public class EmergencyShuttleSpecification {
    private static final int UNLIMITED_COUNT = Integer.MAX_VALUE;

    private final EmergencyShuttleType type;
    private final int capacity;
    private final int cost;
    private final int maxCount;

    public EmergencyShuttleSpecification(EmergencyShuttleType type, int capacity, int cost, int maxCount) {
        this.type = type;
        this.capacity = capacity;
        this.cost = cost;
        this.maxCount = maxCount;
    }

    public static EmergencyShuttleSpecification unlimited(EmergencyShuttleType type, int capacity, int cost) {
        return new EmergencyShuttleSpecification(type, capacity, cost, UNLIMITED_COUNT);
    }

    public EmergencyShuttleType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCost() {
        return cost;
    }

    public boolean allowsShuttleNumber(int alreadyOpenedCount) {
        return alreadyOpenedCount < maxCount;
    }

    public EmergencyShuttle createShuttle() {
        return new EmergencyShuttle(this);
    }
}
