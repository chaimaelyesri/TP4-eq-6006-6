package uspace.application.cruise.emergencyShuttle;

import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleCrewMemberDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleManifestDto;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleTravelerDto;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.crew.crewMember.CrewMember;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttle;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleManifest;

import java.util.List;

public class EmergencyShuttleManifestAssembler {

    public EmergencyShuttleManifestDto toDto(EmergencyShuttleManifest manifest) {
        List<EmergencyShuttleDto> shuttles = manifest.getShuttles().stream().map(this::toDto).toList();
        return new EmergencyShuttleManifestDto(manifest.getTotalCost(), shuttles);
    }

    private EmergencyShuttleDto toDto(EmergencyShuttle shuttle) {
        List<EmergencyShuttleTravelerDto> travelers = shuttle.getTravelers().stream().map(this::toDto).toList();
        List<EmergencyShuttleCrewMemberDto> crewMembers = shuttle.getCrewMembers().stream().map(this::toDto).toList();
        return new EmergencyShuttleDto(shuttle.getType().name(), travelers, crewMembers);
    }

    private EmergencyShuttleTravelerDto toDto(Traveler traveler) {
        return new EmergencyShuttleTravelerDto(traveler.getId().toString(), traveler.getName().toString());
    }

    private EmergencyShuttleCrewMemberDto toDto(CrewMember crewMember) {
        return new EmergencyShuttleCrewMemberDto(crewMember.getEmployeeId().toString(), crewMember.getName().toString());
    }
}
