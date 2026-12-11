package uspace.multiComponents.glue;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Etantdonné;
import io.cucumber.java.fr.Quand;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.multiComponents.util.APIHelper;
import uspace.multiComponents.util.ResponseMemory;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

public class CabinStepDefinition {
    private static final String CRUISE_ID = UspaceMain.DEFAULT_CRUISE_ID;
    private static final String VALID_ACCOUNT_USERNAME = "cabinAccountUsername";
    private static final String VALID_HOME_PLANET_NAME = "Terre";
    private static final String VALID_ADULT_NAME = "John Doe";
    private final Map<String, String> bookingIdsByAlias = new HashMap<>();

    @Etantdonné("la réservation {string} de {int} voyageurs en cabine {string} en date du {string}")
    public void laReservation(String bookingAlias, int travelerCount, String cabinType, String bookingDateTime) {
        APIHelper.createAccount(VALID_ACCOUNT_USERNAME, VALID_HOME_PLANET_NAME);
        Response bookingResponse = APIHelper.createBooking(CRUISE_ID, VALID_ACCOUNT_USERNAME, cabinType, bookingDateTime,
                                                           Collections.nCopies(travelerCount, VALID_ADULT_NAME),
                                                           List.of(), List.of());
        bookingResponse.then().statusCode(201);
        bookingIdsByAlias.put(bookingAlias, bookingResponse.getHeader("Location").split("bookings/")[1]);
    }

    @Quand("on obtient l'attribution des cabines selon le critère {string}")
    public void onObtientLAttributionDesCabines(String criteria) {
        ResponseMemory.setResponse(APIHelper.getCabinAttributions(CRUISE_ID, criteria));
    }

    @Quand("on obtient l'attribution des cabines de la croisière {string} selon le critère {string}")
    public void onObtientLAttributionDesCabinesDeLaCroisiere(String cruiseId, String criteria) {
        ResponseMemory.setResponse(APIHelper.getCabinAttributions(cruiseId, criteria));
    }

    @Alors("{int} cabines sont attribuées")
    public void cabinesSontAttribuees(int cabinCount) {
        ResponseMemory.getResponse().then().body("cabins", hasSize(cabinCount));
    }

    @Alors("la cabine {string} de catégorie {string} est attribuée à la réservation {string}")
    public void laCabineEstAttribueeALaReservation(String cabinId, String category, String bookingAlias) {
        String cabinPath = "cabins.find { it.cabinId == '" + cabinId + "' }";
        ResponseMemory.getResponse().then()
                      .body(cabinPath + ".bookingId", equalTo(bookingIdsByAlias.get(bookingAlias)))
                      .body(cabinPath + ".category", equalTo(category));
    }
}
