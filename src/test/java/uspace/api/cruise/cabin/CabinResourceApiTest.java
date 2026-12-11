package uspace.api.cruise.cabin;

import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import uspace.api.exceptions.ErrorResponse;
import uspace.application.cruise.cabin.CabinService;
import uspace.application.cruise.cabin.dtos.CabinAttributionDto;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;
import uspace.domain.cruise.cabin.attribution.exceptions.InvalidCabinAttributionCriteriaException;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("component")
class CabinResourceApiTest extends JerseyTest {
    private static final String ANY_CRUISE_ID = "ANY_CRUISE_ID";
    private static final String ANY_CRITERIA = "travelers";
    private CabinService cabinServiceMock;

    @Override
    protected Application configure() {
        cabinServiceMock = mock(CabinService.class);

        return new ResourceConfig()
                .packages("uspace.api.exceptions")
                .register(JacksonFeature.withoutExceptionMappers())
                .register(new CabinResource(cabinServiceMock));
    }

    @Test
    void givenCruiseNotFound_whenGetCabinAttributions_thenReturnCruiseNotFoundError() {
        when(cabinServiceMock.getCabinAttributions(ANY_CRUISE_ID, ANY_CRITERIA)).thenThrow(new CruiseNotFoundException());

        Response response = callGetCabinAttributions(ANY_CRITERIA);

        assertEquals(404, response.getStatus());
        ErrorResponse errorResponse = response.readEntity(ErrorResponse.class);
        assertEquals("CRUISE_NOT_FOUND", errorResponse.error);
    }

    @Test
    void givenInvalidCriteria_whenGetCabinAttributions_thenReturnInvalidCabinAttributionCriteriaError() {
        String invalidCriteria = "invalidCriteria";
        when(cabinServiceMock.getCabinAttributions(ANY_CRUISE_ID, invalidCriteria))
                .thenThrow(new InvalidCabinAttributionCriteriaException());

        Response response = callGetCabinAttributions(invalidCriteria);

        assertEquals(400, response.getStatus());
        ErrorResponse errorResponse = response.readEntity(ErrorResponse.class);
        assertEquals("INVALID_CABIN_ATTRIBUTION_CRITERIA", errorResponse.error);
        assertEquals("Invalid cabin attribution criteria. It must be one of: bookingDateTime, travelers.",
                     errorResponse.description);
    }

    @Test
    void givenValidCriteria_whenGetCabinAttributions_thenReturnOkWithCabins() {
        CabinAttributionsDto anyCabinAttributions = new CabinAttributionsDto(
                List.of(new CabinAttributionDto("A1", "ANY_BOOKING_ID", "STANDARD")));
        when(cabinServiceMock.getCabinAttributions(ANY_CRUISE_ID, ANY_CRITERIA)).thenReturn(anyCabinAttributions);

        Response response = callGetCabinAttributions(ANY_CRITERIA);

        assertEquals(200, response.getStatus());
        CabinAttributionsDto body = response.readEntity(CabinAttributionsDto.class);
        assertEquals(1, body.cabins.size());
        assertEquals("A1", body.cabins.get(0).cabinId);
        assertEquals("ANY_BOOKING_ID", body.cabins.get(0).bookingId);
        assertEquals("STANDARD", body.cabins.get(0).category);
    }

    private Response callGetCabinAttributions(String criteria) {
        return target("/cruises/" + ANY_CRUISE_ID + "/cabins").queryParam("criteria", criteria).request().get();
    }
}
