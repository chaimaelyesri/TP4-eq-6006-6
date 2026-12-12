package uspace.application.cruise.emergencyShuttle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.cruise.emergencyShuttle.dtos.EmergencyShuttleManifestDto;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleFleet;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleManifest;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmergencyShuttleServiceTest {
    private static final String ANY_CRUISE_ID_STR = "ANY_CRUISE_ID";
    private static final CruiseId ANY_CRUISE_ID = new CruiseId(ANY_CRUISE_ID_STR);

    private EmergencyShuttleService emergencyShuttleService;
    @Mock
    private CruiseRepository cruiseRepositoryMock;
    @Mock
    private EmergencyShuttleFleet emergencyShuttleFleetMock;
    @Mock
    private Cruise cruiseMock;
    @Mock
    private EmergencyShuttleManifest emergencyShuttleManifestMock;
    @Mock
    private EmergencyShuttleManifestAssembler emergencyShuttleManifestAssemblerMock;

    @BeforeEach
    void createEmergencyShuttleService() {
        emergencyShuttleService = new EmergencyShuttleService(cruiseRepositoryMock, emergencyShuttleFleetMock,
                                                              emergencyShuttleManifestAssemblerMock);
    }

    @Test
    void givenNonExistingCruise_whenGetEmergencyShuttleManifest_thenThrowCruiseNotFoundException() {
        when(cruiseRepositoryMock.findById(ANY_CRUISE_ID)).thenReturn(null);

        Executable getManifest = () -> emergencyShuttleService.getEmergencyShuttleManifest(ANY_CRUISE_ID_STR);

        assertThrows(CruiseNotFoundException.class, getManifest);
    }

    @Test
    void givenExistingCruise_whenGetEmergencyShuttleManifest_thenReturnAssembledManifestFromCruise() {
        EmergencyShuttleManifestDto expectedDto = new EmergencyShuttleManifestDto();
        when(cruiseRepositoryMock.findById(ANY_CRUISE_ID)).thenReturn(cruiseMock);
        when(cruiseMock.getEmergencyShuttleManifest(emergencyShuttleFleetMock)).thenReturn(emergencyShuttleManifestMock);
        when(emergencyShuttleManifestAssemblerMock.toDto(emergencyShuttleManifestMock)).thenReturn(expectedDto);

        EmergencyShuttleManifestDto dto = emergencyShuttleService.getEmergencyShuttleManifest(ANY_CRUISE_ID_STR);

        assertSame(expectedDto, dto);
    }
}
