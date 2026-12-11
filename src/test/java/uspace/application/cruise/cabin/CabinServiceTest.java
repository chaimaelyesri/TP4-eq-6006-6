package uspace.application.cruise.cabin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.cabin.Cabin;
import uspace.domain.cruise.cabin.CabinId;
import uspace.domain.cruise.cabin.CabinRegistry;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.Cabins;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;
import uspace.domain.cruise.cabin.attribution.CabinAttributionCriteria;
import uspace.domain.cruise.cabin.attribution.exceptions.InvalidCabinAttributionCriteriaException;
import uspace.domain.cruise.cabin.attribution.ordering.BookingOrderingStrategy;
import uspace.domain.cruise.cabin.attribution.ordering.BookingOrderingStrategyFactory;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CabinServiceTest {
    private static final String ANY_CRUISE_ID_STR = "ANY_CRUISE_ID";
    private static final CruiseId ANY_CRUISE_ID = new CruiseId(ANY_CRUISE_ID_STR);
    private static final String TRAVELERS_CRITERIA = "travelers";
    private static final String INVALID_CRITERIA = "invalidCriteria";
    private static final CabinAttribution ANY_CABIN_ATTRIBUTION = new CabinAttribution(
            new Cabin(new CabinId("A1"), CabinType.STANDARD), new BookingId("ANY_BOOKING_ID"));
    private CabinService cabinService;
    @Mock
    private CruiseRepository cruiseRepositoryMock;
    @Mock
    private CabinRegistry cabinRegistryMock;
    @Mock
    private BookingOrderingStrategyFactory bookingOrderingStrategyFactoryMock;
    @Mock
    private BookingOrderingStrategy bookingOrderingStrategyMock;
    @Mock
    private Cruise cruiseMock;
    @Mock
    private Cabins cabinsMock;

    @BeforeEach
    void createCabinService() {
        cabinService = new CabinService(cruiseRepositoryMock, cabinRegistryMock, bookingOrderingStrategyFactoryMock,
                                        new CabinAttributionAssembler());
    }

    @Test
    void givenNonExistingCruise_whenGetCabinAttributions_thenThrowCruiseNotFoundException() {
        when(cruiseRepositoryMock.findById(ANY_CRUISE_ID)).thenReturn(null);

        Executable getCabinAttributions = () -> cabinService.getCabinAttributions(ANY_CRUISE_ID_STR, TRAVELERS_CRITERIA);

        assertThrows(CruiseNotFoundException.class, getCabinAttributions);
    }

    @Test
    void givenInvalidCriteria_whenGetCabinAttributions_thenThrowInvalidCabinAttributionCriteriaException() {
        when(cruiseRepositoryMock.findById(ANY_CRUISE_ID)).thenReturn(cruiseMock);

        Executable getCabinAttributions = () -> cabinService.getCabinAttributions(ANY_CRUISE_ID_STR, INVALID_CRITERIA);

        assertThrows(InvalidCabinAttributionCriteriaException.class, getCabinAttributions);
    }

    @Test
    void givenValidCriteria_whenGetCabinAttributions_thenReturnCabinsAttributedByCruiseWithMatchingStrategy() {
        when(cruiseRepositoryMock.findById(ANY_CRUISE_ID)).thenReturn(cruiseMock);
        when(bookingOrderingStrategyFactoryMock.create(CabinAttributionCriteria.TRAVELERS)).thenReturn(bookingOrderingStrategyMock);
        when(cabinRegistryMock.findAllCabins()).thenReturn(cabinsMock);
        when(cruiseMock.attributeCabins(cabinsMock, bookingOrderingStrategyMock)).thenReturn(List.of(ANY_CABIN_ATTRIBUTION));

        CabinAttributionsDto dto = cabinService.getCabinAttributions(ANY_CRUISE_ID_STR, TRAVELERS_CRITERIA);

        assertEquals(1, dto.cabins.size());
        assertEquals("A1", dto.cabins.get(0).cabinId);
        assertEquals("ANY_BOOKING_ID", dto.cabins.get(0).bookingId);
        assertEquals("STANDARD", dto.cabins.get(0).category);
    }
}
