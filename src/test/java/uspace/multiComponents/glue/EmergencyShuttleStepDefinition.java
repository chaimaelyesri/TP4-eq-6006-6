package uspace.multiComponents.glue;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Etantdonné;
import io.cucumber.java.fr.Quand;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.multiComponents.util.APIHelper;
import uspace.multiComponents.util.ResponseMemory;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

public class EmergencyShuttleStepDefinition {
    private static final String CRUISE_ID = UspaceMain.DEFAULT_CRUISE_ID;
    private static final String VALID_ACCOUNT_USERNAME = "emergencyShuttleAccountUsername";
    private static final String VALID_HOME_PLANET_NAME = "Terre";
    private static final String VALID_CABIN_TYPE = "STANDARD";
    private static final String VALID_BOOKING_DATE_TIME = "2084-01-01T12:00";
    private static final String VALID_TRAVELER_NAME = "John Doe";

    @Etantdonné("une réservation de {int} voyageurs")
    public void uneReservationDeVoyageurs(int travelerCount) {
        APIHelper.createAccount(VALID_ACCOUNT_USERNAME, VALID_HOME_PLANET_NAME);
        Response bookingResponse = APIHelper.createBooking(CRUISE_ID, VALID_ACCOUNT_USERNAME, VALID_CABIN_TYPE,
                                                           VALID_BOOKING_DATE_TIME,
                                                           Collections.nCopies(travelerCount, VALID_TRAVELER_NAME),
                                                           List.of(), List.of());
        bookingResponse.then().statusCode(201);
    }

    @Etantdonné("le membre d'équipage {string}")
    public void leMembreDEquipage(String employeeId) {
        APIHelper.createCrewMember(CRUISE_ID, employeeId, "Jane Doe").then().statusCode(201);
    }

    @Quand("on obtient le manifeste des navettes d'urgence")
    public void onObtientLeManifesteDesNavettesDUrgence() {
        ResponseMemory.setResponse(APIHelper.getEmergencyShuttleManifest(CRUISE_ID));
    }

    @Quand("on obtient le manifeste des navettes d'urgence de la croisière {string}")
    public void onObtientLeManifesteDesNavettesDUrgenceDeLaCroisiere(String cruiseId) {
        ResponseMemory.setResponse(APIHelper.getEmergencyShuttleManifest(cruiseId));
    }

    @Alors("{int} navettes d'urgence sont obtenues")
    public void navettesDUrgenceSontObtenues(int shuttleCount) {
        ResponseMemory.getResponse().then().body("emergencyShuttles", hasSize(shuttleCount));
    }

    @Alors("le coût total du manifeste est {int}")
    public void leCoutTotalDuManifesteEst(int cost) {
        ResponseMemory.getResponse().then().body("cost", equalTo(cost));
    }

    @Alors("la navette d'urgence {int} est de type {string}")
    public void laNavetteDUrgenceEstDeType(int index, String type) {
        ResponseMemory.getResponse().then().body("emergencyShuttles[" + index + "].type", equalTo(type));
    }

    @Alors("la navette d'urgence {int} contient {int} voyageurs et {int} membres d'équipage")
    public void laNavetteDUrgenceContient(int index, int travelerCount, int crewMemberCount) {
        ResponseMemory.getResponse().then()
                      .body("emergencyShuttles[" + index + "].travelers", hasSize(travelerCount))
                      .body("emergencyShuttles[" + index + "].crewMembers", hasSize(crewMemberCount));
    }
}
