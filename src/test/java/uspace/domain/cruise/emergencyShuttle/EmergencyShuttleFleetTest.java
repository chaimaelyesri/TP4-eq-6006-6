package uspace.domain.cruise.emergencyShuttle;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.crewOccupants;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.travelerOccupants;

class EmergencyShuttleFleetTest {
    private static final int RESCUE_CAPACITY = 2;
    private static final int RESCUE_COST = 100;
    private static final int RESCUE_COUNT = 2;
    private static final int STANDARD_CAPACITY = 2;
    private static final int STANDARD_COST = 10;

    private final EmergencyShuttleFleet fleet = new EmergencyShuttleFleet(List.of(
            new EmergencyShuttleSpecification(EmergencyShuttleType.RESCUE_SHIP, RESCUE_CAPACITY, RESCUE_COST, RESCUE_COUNT),
            EmergencyShuttleSpecification.unlimited(EmergencyShuttleType.STANDARD_SHUTTLE, STANDARD_CAPACITY, STANDARD_COST)));

    @Test
    void givenNoOccupant_whenAllocate_thenManifestIsEmpty() {
        EmergencyShuttleManifest manifest = fleet.allocate(List.of());

        assertTrue(manifest.getShuttles().isEmpty());
        assertEquals(0, manifest.getTotalCost());
    }

    @Test
    void givenOccupants_whenAllocate_thenRescueShipsAreAllocatedFirst() {
        EmergencyShuttleManifest manifest = fleet.allocate(travelerOccupants(1));

        assertEquals(1, manifest.getShuttles().size());
        assertEquals(EmergencyShuttleType.RESCUE_SHIP, manifest.getShuttles().get(0).getType());
    }

    @Test
    void givenOccupants_whenAllocate_thenTheLastShuttleIsFilledBeforeOpeningAnother() {
        EmergencyShuttleManifest manifest = fleet.allocate(travelerOccupants(3));

        List<EmergencyShuttle> shuttles = manifest.getShuttles();
        assertEquals(2, shuttles.size());
        assertEquals(RESCUE_CAPACITY, occupantCount(shuttles.get(0)));
        assertEquals(1, occupantCount(shuttles.get(1)));
    }

    @Test
    void givenMoreOccupantsThanRescueCapacity_whenAllocate_thenOverflowsToStandardShuttles() {
        EmergencyShuttleManifest manifest = fleet.allocate(travelerOccupants(5));

        List<EmergencyShuttle> shuttles = manifest.getShuttles();
        assertEquals(3, shuttles.size());
        assertEquals(EmergencyShuttleType.RESCUE_SHIP, shuttles.get(0).getType());
        assertEquals(EmergencyShuttleType.RESCUE_SHIP, shuttles.get(1).getType());
        assertEquals(EmergencyShuttleType.STANDARD_SHUTTLE, shuttles.get(2).getType());
    }

    @Test
    void givenTravelersAndCrewMembers_whenAllocate_thenTravelersAreSeatedBeforeCrewMembers() {
        List<EmergencyShuttleOccupant> occupants = new ArrayList<>(travelerOccupants(3));
        occupants.addAll(crewOccupants(1));

        EmergencyShuttleManifest manifest = fleet.allocate(occupants);

        List<EmergencyShuttle> shuttles = manifest.getShuttles();
        assertEquals(2, shuttles.get(0).getTravelers().size());
        assertEquals(0, shuttles.get(0).getCrewMembers().size());
        assertEquals(1, shuttles.get(1).getTravelers().size());
        assertEquals(1, shuttles.get(1).getCrewMembers().size());
    }

    @Test
    void whenAllocate_thenNoEmptyShuttleIsReturned() {
        EmergencyShuttleManifest manifest = fleet.allocate(travelerOccupants(5));

        assertTrue(manifest.getShuttles().stream().noneMatch(EmergencyShuttle::isEmpty));
    }

    @Test
    void whenAllocate_thenTotalCostIsTheSumOfUsedShuttlesCost() {
        EmergencyShuttleManifest manifest = fleet.allocate(travelerOccupants(5));

        assertEquals(RESCUE_COST + RESCUE_COST + STANDARD_COST, manifest.getTotalCost());
    }

    private int occupantCount(EmergencyShuttle shuttle) {
        return shuttle.getTravelers().size() + shuttle.getCrewMembers().size();
    }
}
