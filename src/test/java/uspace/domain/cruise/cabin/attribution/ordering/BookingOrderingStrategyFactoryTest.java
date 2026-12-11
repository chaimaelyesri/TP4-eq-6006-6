package uspace.domain.cruise.cabin.attribution.ordering;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.cabin.attribution.CabinAttributionCriteria;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class BookingOrderingStrategyFactoryTest {
    private BookingOrderingStrategyFactory factory;

    @BeforeEach
    void createFactory() {
        factory = new BookingOrderingStrategyFactory();
    }

    @Test
    void givenBookingDateTimeCriteria_whenCreate_thenReturnBookingDateTimeOrderingStrategy() {
        BookingOrderingStrategy strategy = factory.create(CabinAttributionCriteria.BOOKING_DATE_TIME);

        assertInstanceOf(BookingDateTimeOrderingStrategy.class, strategy);
    }

    @Test
    void givenTravelersCriteria_whenCreate_thenReturnTravelersCountOrderingStrategy() {
        BookingOrderingStrategy strategy = factory.create(CabinAttributionCriteria.TRAVELERS);

        assertInstanceOf(TravelersCountOrderingStrategy.class, strategy);
    }
}
