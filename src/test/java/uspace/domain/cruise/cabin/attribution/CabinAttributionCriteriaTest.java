package uspace.domain.cruise.cabin.attribution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import uspace.domain.cruise.cabin.attribution.exceptions.InvalidCabinAttributionCriteriaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CabinAttributionCriteriaTest {

    @Test
    void givenBookingDateTime_whenFromString_thenReturnBookingDateTimeCriteria() {
        CabinAttributionCriteria criteria = CabinAttributionCriteria.fromString("bookingDateTime");

        assertEquals(CabinAttributionCriteria.BOOKING_DATE_TIME, criteria);
    }

    @Test
    void givenTravelers_whenFromString_thenReturnTravelersCriteria() {
        CabinAttributionCriteria criteria = CabinAttributionCriteria.fromString("travelers");

        assertEquals(CabinAttributionCriteria.TRAVELERS, criteria);
    }

    @Test
    void givenInvalidCriteria_whenFromString_thenThrowInvalidCabinAttributionCriteriaException() {
        Executable fromString = () -> CabinAttributionCriteria.fromString("invalidCriteria");

        assertThrows(InvalidCabinAttributionCriteriaException.class, fromString);
    }

    @Test
    void givenNullCriteria_whenFromString_thenThrowInvalidCabinAttributionCriteriaException() {
        Executable fromString = () -> CabinAttributionCriteria.fromString(null);

        assertThrows(InvalidCabinAttributionCriteriaException.class, fromString);
    }
}
