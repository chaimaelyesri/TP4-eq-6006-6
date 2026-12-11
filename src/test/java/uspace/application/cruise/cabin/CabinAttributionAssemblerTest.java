package uspace.application.cruise.cabin;

import org.junit.jupiter.api.Test;
import uspace.application.cruise.cabin.dtos.CabinAttributionDto;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.cabin.Cabin;
import uspace.domain.cruise.cabin.CabinId;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CabinAttributionAssemblerTest {
    private static final String ANY_CABIN_ID = "A1";
    private static final String ANY_OTHER_CABIN_ID = "K1";
    private static final String ANY_BOOKING_ID = "ANY_BOOKING_ID";
    private static final String ANY_OTHER_BOOKING_ID = "ANY_OTHER_BOOKING_ID";
    private final CabinAttributionAssembler assembler = new CabinAttributionAssembler();

    @Test
    void givenNoAttribution_whenToDto_thenReturnEmptyCabins() {
        CabinAttributionsDto dto = assembler.toDto(List.of());

        assertTrue(dto.cabins.isEmpty());
    }

    @Test
    void givenAttributions_whenToDto_thenReturnCabinsInSameOrderWithTheirDetails() {
        CabinAttribution attribution = new CabinAttribution(new Cabin(new CabinId(ANY_CABIN_ID), CabinType.STANDARD),
                                                            new BookingId(ANY_BOOKING_ID));
        CabinAttribution otherAttribution = new CabinAttribution(new Cabin(new CabinId(ANY_OTHER_CABIN_ID), CabinType.DELUXE),
                                                                 new BookingId(ANY_OTHER_BOOKING_ID));

        CabinAttributionsDto dto = assembler.toDto(List.of(attribution, otherAttribution));

        assertEquals(2, dto.cabins.size());
        assertCabinDto(dto.cabins.get(0), ANY_CABIN_ID, ANY_BOOKING_ID, "STANDARD");
        assertCabinDto(dto.cabins.get(1), ANY_OTHER_CABIN_ID, ANY_OTHER_BOOKING_ID, "DELUXE");
    }

    private void assertCabinDto(CabinAttributionDto cabinDto, String cabinId, String bookingId, String category) {
        assertEquals(cabinId, cabinDto.cabinId);
        assertEquals(bookingId, cabinDto.bookingId);
        assertEquals(category, cabinDto.category);
    }
}
