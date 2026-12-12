package uspace.domain.cruise.emergencyShuttle;

import uspace.domain.cruise.booking.traveler.AdultTraveler;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.booking.traveler.TravelerId;
import uspace.domain.cruise.booking.traveler.TravelerName;
import uspace.domain.cruise.crew.crewMember.CrewMember;
import uspace.domain.cruise.crew.crewMember.CrewMemberName;
import uspace.domain.cruise.crew.crewMember.employeeId.EmployeeId;
import uspace.domain.cruise.oxygen.Oxygen;

import java.util.ArrayList;
import java.util.List;

public class EmergencyShuttleTestFactory {
    private static final Oxygen ANY_OXYGEN = new Oxygen(250);

    public static Traveler createTraveler(String id) {
        return new AdultTraveler(new TravelerId(id), new TravelerName("Traveler " + id), new ArrayList<>(), ANY_OXYGEN,
                                 new ArrayList<>());
    }

    public static CrewMember createCrewMember(String employeeId) {
        return new CrewMember(new EmployeeId(employeeId), new CrewMemberName("Crew " + employeeId), ANY_OXYGEN);
    }

    public static List<EmergencyShuttleOccupant> travelerOccupants(int count) {
        List<EmergencyShuttleOccupant> occupants = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            occupants.add(new TravelerOccupant(createTraveler("T" + i)));
        }
        return occupants;
    }

    public static List<EmergencyShuttleOccupant> crewOccupants(int count) {
        List<EmergencyShuttleOccupant> occupants = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            occupants.add(new CrewMemberOccupant(createCrewMember("CRW" + i)));
        }
        return occupants;
    }
}
