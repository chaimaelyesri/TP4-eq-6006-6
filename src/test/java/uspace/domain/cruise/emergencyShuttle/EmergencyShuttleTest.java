package uspace.domain.cruise.emergencyShuttle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.createCrewMember;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.createTraveler;

class EmergencyShuttleTest {
    private static final int CAPACITY = 2;
    private static final int COST = 50_000;
    private EmergencyShuttle shuttle;

    @BeforeEach
    void createShuttle() {
        shuttle = new EmergencyShuttle(
                new EmergencyShuttleSpecification(EmergencyShuttleType.STANDARD_SHUTTLE, CAPACITY, COST, 1));
    }

    @Test
    void givenNewShuttle_thenIsEmpty() {
        assertTrue(shuttle.isEmpty());
        assertFalse(shuttle.isFull());
    }

    @Test
    void givenShuttleFilledToCapacity_thenIsFull() {
        shuttle.board(createTraveler("T1"));
        shuttle.board(createCrewMember("CRW1"));

        assertTrue(shuttle.isFull());
        assertFalse(shuttle.isEmpty());
    }

    @Test
    void whenBoardTravelerAndCrewMember_thenEachIsKeptInItsOwnList() {
        shuttle.board(createTraveler("T1"));
        shuttle.board(createCrewMember("CRW1"));

        assertEquals(1, shuttle.getTravelers().size());
        assertEquals(1, shuttle.getCrewMembers().size());
    }

    @Test
    void whenGetCost_thenReturnSpecificationCost() {
        assertEquals(COST, shuttle.getCost());
    }

    @Test
    void whenGetType_thenReturnSpecificationType() {
        assertEquals(EmergencyShuttleType.STANDARD_SHUTTLE, shuttle.getType());
    }
}
