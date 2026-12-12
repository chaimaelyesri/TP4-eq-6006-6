package uspace.domain.cruise.emergencyShuttle;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.createTraveler;

class EmergencyShuttleManifestTest {

    @Test
    void whenGetTotalCost_thenReturnSumOfShuttlesCost() {
        EmergencyShuttle rescueShip = filledShuttle(EmergencyShuttleType.RESCUE_SHIP, 150_000);
        EmergencyShuttle standardShuttle = filledShuttle(EmergencyShuttleType.STANDARD_SHUTTLE, 50_000);
        EmergencyShuttleManifest manifest = new EmergencyShuttleManifest(List.of(rescueShip, standardShuttle));

        assertEquals(200_000, manifest.getTotalCost());
    }

    @Test
    void givenNoShuttle_whenGetTotalCost_thenReturnZero() {
        EmergencyShuttleManifest manifest = new EmergencyShuttleManifest(List.of());

        assertEquals(0, manifest.getTotalCost());
    }

    private EmergencyShuttle filledShuttle(EmergencyShuttleType type, int cost) {
        EmergencyShuttle shuttle = new EmergencyShuttle(new EmergencyShuttleSpecification(type, 50, cost, 5));
        shuttle.board(createTraveler("T1"));
        return shuttle;
    }
}
