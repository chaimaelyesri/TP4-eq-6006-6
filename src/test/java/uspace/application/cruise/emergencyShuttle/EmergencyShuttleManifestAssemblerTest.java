package uspace.application.cruise.emergencyShuttle;

import org.junit.jupiter.api.Test;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleManifestDto;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttle;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleManifest;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleSpecification;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.createCrewMember;
import static uspace.domain.cruise.emergencyShuttle.EmergencyShuttleTestFactory.createTraveler;

class EmergencyShuttleManifestAssemblerTest {
    private final EmergencyShuttleManifestAssembler assembler = new EmergencyShuttleManifestAssembler();

    @Test
    void whenToDto_thenCostAndShuttlesAreMapped() {
        EmergencyShuttle shuttle = new EmergencyShuttle(
                new EmergencyShuttleSpecification(EmergencyShuttleType.RESCUE_SHIP, 50, 150_000, 5));
        shuttle.board(createTraveler("T1"));
        shuttle.board(createCrewMember("CRW1"));
        EmergencyShuttleManifest manifest = new EmergencyShuttleManifest(List.of(shuttle));

        EmergencyShuttleManifestDto dto = assembler.toDto(manifest);

        assertEquals(150_000, dto.cost);
        assertEquals(1, dto.emergencyShuttles.size());
        assertEquals("RESCUE_SHIP", dto.emergencyShuttles.get(0).type);
        assertEquals(1, dto.emergencyShuttles.get(0).travelers.size());
        assertEquals("T1", dto.emergencyShuttles.get(0).travelers.get(0).travelerId);
        assertEquals("Traveler T1", dto.emergencyShuttles.get(0).travelers.get(0).travelerName);
        assertEquals(1, dto.emergencyShuttles.get(0).crewMembers.size());
        assertEquals("CRW1", dto.emergencyShuttles.get(0).crewMembers.get(0).employeeId);
        assertEquals("Crew CRW1", dto.emergencyShuttles.get(0).crewMembers.get(0).crewMemberName);
    }

    @Test
    void givenEmptyManifest_whenToDto_thenNoShuttlesAndZeroCost() {
        EmergencyShuttleManifestDto dto = assembler.toDto(new EmergencyShuttleManifest(List.of()));

        assertEquals(0, dto.cost);
        assertEquals(0, dto.emergencyShuttles.size());
    }
}
