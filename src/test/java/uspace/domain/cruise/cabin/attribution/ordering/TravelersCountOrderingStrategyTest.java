package uspace.domain.cruise.cabin.attribution.ordering;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.cabin.CabinType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uspace.domain.cruise.cabin.attribution.ordering.BookingTestFactory.createBooking;

class TravelersCountOrderingStrategyTest {
    private static final CabinType ANY_CABIN_TYPE = CabinType.STANDARD;
    private TravelersCountOrderingStrategy strategy;

    @BeforeEach
    void createStrategy() {
        strategy = new TravelersCountOrderingStrategy();
    }

    @Test
    void givenNoBooking_whenOrder_thenReturnEmptyList() {
        List<Booking> orderedBookings = strategy.order(List.of());

        assertTrue(orderedBookings.isEmpty());
    }

    @Test
    void givenBookingsWithDifferentNumberOfTravelers_whenOrder_thenReturnBookingsWithMostTravelersFirst() {
        Booking bookingWithOneTraveler = createBooking(ANY_CABIN_TYPE, 1, 1);
        Booking bookingWithThreeTravelers = createBooking(ANY_CABIN_TYPE, 2, 3);
        Booking bookingWithTwoTravelers = createBooking(ANY_CABIN_TYPE, 3, 2);

        List<Booking> orderedBookings = strategy.order(List.of(bookingWithOneTraveler, bookingWithThreeTravelers, bookingWithTwoTravelers));

        assertEquals(List.of(bookingWithThreeTravelers, bookingWithTwoTravelers, bookingWithOneTraveler), orderedBookings);
    }

    @Test
    void givenBookingsWithSameNumberOfTravelers_whenOrder_thenReturnBookingsOrderedByBookingDateTime() {
        Booking laterBooking = createBooking(ANY_CABIN_TYPE, 5, 2);
        Booking earlierBooking = createBooking(ANY_CABIN_TYPE, 1, 2);

        List<Booking> orderedBookings = strategy.order(List.of(laterBooking, earlierBooking));

        assertEquals(List.of(earlierBooking, laterBooking), orderedBookings);
    }

    @Test
    void givenExampleFromSpecification_whenOrder_thenReturnExpectedOrder() {
        Booking r1 = createBooking(ANY_CABIN_TYPE, 1, 1);
        Booking r2 = createBooking(ANY_CABIN_TYPE, 2, 2);
        Booking r3 = createBooking(ANY_CABIN_TYPE, 3, 2);
        Booking r4 = createBooking(ANY_CABIN_TYPE, 4, 3);

        List<Booking> orderedBookings = strategy.order(List.of(r1, r2, r3, r4));

        assertEquals(List.of(r4, r2, r3, r1), orderedBookings);
    }
}
