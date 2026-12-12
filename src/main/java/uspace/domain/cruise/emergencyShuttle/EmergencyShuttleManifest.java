package uspace.domain.cruise.emergencyShuttle;

import java.util.List;

public class EmergencyShuttleManifest {
    private final List<EmergencyShuttle> shuttles;

    public EmergencyShuttleManifest(List<EmergencyShuttle> shuttles) {
        this.shuttles = shuttles;
    }

    public List<EmergencyShuttle> getShuttles() {
        return List.copyOf(shuttles);
    }

    public int getTotalCost() {
        return shuttles.stream().mapToInt(EmergencyShuttle::getCost).sum();
    }
}
