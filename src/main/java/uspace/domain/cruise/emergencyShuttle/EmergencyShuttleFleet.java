package uspace.domain.cruise.emergencyShuttle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class EmergencyShuttleFleet {
    private final List<EmergencyShuttleSpecification> specificationsInPriorityOrder;

    public EmergencyShuttleFleet(List<EmergencyShuttleSpecification> specificationsInPriorityOrder) {
        this.specificationsInPriorityOrder = specificationsInPriorityOrder;
    }

    public EmergencyShuttleManifest allocate(List<EmergencyShuttleOccupant> occupants) {
        List<EmergencyShuttle> shuttles = new ArrayList<>();
        Iterator<EmergencyShuttleOccupant> remainingOccupants = occupants.iterator();

        for (EmergencyShuttleSpecification specification : specificationsInPriorityOrder) {
            int openedShuttles = 0;
            while (remainingOccupants.hasNext() && specification.allowsShuttleNumber(openedShuttles)) {
                shuttles.add(fillShuttle(specification.createShuttle(), remainingOccupants));
                openedShuttles++;
            }
        }

        return new EmergencyShuttleManifest(shuttles);
    }

    private EmergencyShuttle fillShuttle(EmergencyShuttle shuttle, Iterator<EmergencyShuttleOccupant> remainingOccupants) {
        while (!shuttle.isFull() && remainingOccupants.hasNext()) {
            remainingOccupants.next().boardOn(shuttle);
        }
        return shuttle;
    }
}
