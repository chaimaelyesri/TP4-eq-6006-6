package uspace.domain.cruise.emergencyShuttle;

import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.crew.crewMember.CrewMember;

import java.util.ArrayList;
import java.util.List;

public class EmergencyShuttle {
    private final EmergencyShuttleSpecification specification;
    private final List<Traveler> travelers = new ArrayList<>();
    private final List<CrewMember> crewMembers = new ArrayList<>();

    public EmergencyShuttle(EmergencyShuttleSpecification specification) {
        this.specification = specification;
    }

    public void board(Traveler traveler) {
        travelers.add(traveler);
    }

    public void board(CrewMember crewMember) {
        crewMembers.add(crewMember);
    }

    public boolean isFull() {
        return occupantCount() >= specification.getCapacity();
    }

    public boolean isEmpty() {
        return occupantCount() == 0;
    }

    public EmergencyShuttleType getType() {
        return specification.getType();
    }

    public int getCost() {
        return specification.getCost();
    }

    public List<Traveler> getTravelers() {
        return List.copyOf(travelers);
    }

    public List<CrewMember> getCrewMembers() {
        return List.copyOf(crewMembers);
    }

    private int occupantCount() {
        return travelers.size() + crewMembers.size();
    }
}
