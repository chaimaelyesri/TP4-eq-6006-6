package uspace.application.cruise.emergencyShuttle;

import jakarta.inject.Inject;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleManifestDto;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleFleet;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleManifest;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

public class EmergencyShuttleService {
    private final CruiseRepository cruiseRepository;
    private final EmergencyShuttleFleet emergencyShuttleFleet;
    private final EmergencyShuttleManifestAssembler emergencyShuttleManifestAssembler;

    @Inject
    public EmergencyShuttleService(CruiseRepository cruiseRepository, EmergencyShuttleFleet emergencyShuttleFleet,
                                   EmergencyShuttleManifestAssembler emergencyShuttleManifestAssembler) {
        this.cruiseRepository = cruiseRepository;
        this.emergencyShuttleFleet = emergencyShuttleFleet;
        this.emergencyShuttleManifestAssembler = emergencyShuttleManifestAssembler;
    }

    public EmergencyShuttleManifestDto getEmergencyShuttleManifest(String cruiseId) {
        Cruise cruise = cruiseRepository.findById(new CruiseId(cruiseId));
        if (cruise == null) {
            throw new CruiseNotFoundException();
        }

        EmergencyShuttleManifest manifest = cruise.getEmergencyShuttleManifest(emergencyShuttleFleet);
        return emergencyShuttleManifestAssembler.toDto(manifest);
    }
}
