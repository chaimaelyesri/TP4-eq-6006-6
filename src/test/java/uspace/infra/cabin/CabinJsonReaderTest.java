package uspace.infra.cabin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.Cabins;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uspace.domain.cruise.cabin.attribution.ordering.BookingTestFactory.createBooking;

class CabinJsonReaderTest {
    private static final String CABINS_JSON = "src/test/java/uspace/infra/cabin/dataTest/cabins.json";
    private static final String NON_EXISTING_JSON = "src/test/java/uspace/infra/cabin/dataTest/nonExisting.json";

    @Test
    void givenCabinsJson_whenFindAllCabins_thenStandardCabinsAreInFileOrder() {
        Cabins cabins = new CabinJsonReader(CABINS_JSON).findAllCabins();

        List<CabinAttribution> attributions = cabins.attribute(bookingsOf(CabinType.STANDARD, 5));

        assertEquals(List.of("A1", "A2", "B1"), cabinIdsOf(attributions));
    }

    @Test
    void givenCabinsJson_whenFindAllCabins_thenCabinsHaveTheirCategory() {
        Cabins cabins = new CabinJsonReader(CABINS_JSON).findAllCabins();

        List<CabinAttribution> attributions = cabins.attribute(bookingsOf(CabinType.SUITE, 5));

        assertEquals(List.of("R1", "R2"), cabinIdsOf(attributions));
        attributions.forEach(attribution -> assertEquals(CabinType.SUITE, attribution.getCategory()));
    }

    @Test
    void givenNonExistingJson_whenFindAllCabins_thenThrowException() {
        Executable findAllCabins = () -> new CabinJsonReader(NON_EXISTING_JSON).findAllCabins();

        assertThrows(RuntimeException.class, findAllCabins);
    }

    private List<Booking> bookingsOf(CabinType cabinType, int count) {
        return IntStream.range(0, count).mapToObj(i -> createBooking(cabinType, i, 1)).toList();
    }

    private List<String> cabinIdsOf(List<CabinAttribution> attributions) {
        return attributions.stream().map(attribution -> attribution.getCabinId().toString()).toList();
    }
}
