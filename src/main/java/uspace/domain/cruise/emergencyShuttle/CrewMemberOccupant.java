package uspace.domain.cruise.emergencyShuttle;

import uspace.domain.cruise.crew.crewMember.CrewMember;

public class CrewMemberOccupant implements EmergencyShuttleOccupant {
    private final CrewMember crewMember;

    public CrewMemberOccupant(CrewMember crewMember) {
        this.crewMember = crewMember;
    }

    @Override
    public void boardOn(EmergencyShuttle shuttle) {
        shuttle.board(crewMember);
    }
}
