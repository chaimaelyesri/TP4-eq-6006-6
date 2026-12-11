package uspace.api.cruise.cabin;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uspace.application.cruise.cabin.CabinService;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;

@Path("/cruises/{cruiseId}/cabins")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CabinResource {

    private final CabinService cabinService;

    @Inject
    public CabinResource(CabinService cabinService) {
        this.cabinService = cabinService;
    }

    @GET
    public Response getCabinAttributions(@PathParam("cruiseId") String cruiseId, @QueryParam("criteria") String criteria) {
        CabinAttributionsDto cabinAttributionsDto = cabinService.getCabinAttributions(cruiseId, criteria);
        return Response.ok(cabinAttributionsDto).build();
    }
}
