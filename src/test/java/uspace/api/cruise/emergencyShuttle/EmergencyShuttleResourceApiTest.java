package uspace.api.cruise.emergencyShuttle;

import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import uspace.api.exceptions.ErrorResponse;
import uspace.application.cruise.emergencyShuttle.EmergencyShuttleService;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleCrewMemberDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleManifestDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleTravelerDto;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("component")
class EmergencyShuttleResourceApiTest extends JerseyTest {
    private static final String ANY_CRUISE_ID = "ANY_CRUISE_ID";
    private EmergencyShuttleService emergencyShuttleServiceMock;

    @Override
    protected Application configure() {
        emergencyShuttleServiceMock = mock(EmergencyShuttleService.class);

        return new ResourceConfig()
                .packages("uspace.api.exceptions")
                .register(JacksonFeature.withoutExceptionMappers())
                .register(new EmergencyShuttleResource(emergencyShuttleServiceMock));
    }

    @Test
    void givenCruiseNotFound_whenGetEmergencyShuttleManifest_thenReturnCruiseNotFoundError() {
        when(emergencyShuttleServiceMock.getEmergencyShuttleManifest(ANY_CRUISE_ID)).thenThrow(new CruiseNotFoundException());

        Response response = callGetEmergencyShuttleManifest();

        assertEquals(404, response.getStatus());
        ErrorResponse errorResponse = response.readEntity(ErrorResponse.class);
        assertEquals("CRUISE_NOT_FOUND", errorResponse.error);
    }

    @Test
    void givenExistingCruise_whenGetEmergencyShuttleManifest_thenReturnOkWithManifest() {
        EmergencyShuttleManifestDto manifest = new EmergencyShuttleManifestDto(150_000, List.of(
                new EmergencyShuttleDto("RESCUE_SHIP",
                                        List.of(new EmergencyShuttleTravelerDto("T1", "John Doe")),
                                        List.of(new EmergencyShuttleCrewMemberDto("ABC123", "Jane Doe")))));
        when(emergencyShuttleServiceMock.getEmergencyShuttleManifest(ANY_CRUISE_ID)).thenReturn(manifest);

        Response response = callGetEmergencyShuttleManifest();

        assertEquals(200, response.getStatus());
        EmergencyShuttleManifestDto body = response.readEntity(EmergencyShuttleManifestDto.class);
        assertEquals(150_000, body.cost);
        assertEquals(1, body.emergencyShuttles.size());
        assertEquals("RESCUE_SHIP", body.emergencyShuttles.get(0).type);
        assertEquals("T1", body.emergencyShuttles.get(0).travelers.get(0).travelerId);
        assertEquals("ABC123", body.emergencyShuttles.get(0).crewMembers.get(0).employeeId);
    }

    private Response callGetEmergencyShuttleManifest() {
        return target("/cruises/" + ANY_CRUISE_ID + "/emergencyShuttles").request().get();
    }
}
