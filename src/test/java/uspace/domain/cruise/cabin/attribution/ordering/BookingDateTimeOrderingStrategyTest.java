package uspace.domain.cruise.cabin.attribution.ordering;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.cabin.CabinType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uspace.domain.cruise.cabin.attribution.ordering.BookingTestFactory.createBooking;

class BookingDateTimeOrderingStrategyTest {
    private static final CabinType ANY_CABIN_TYPE = CabinType.STANDARD;
    private BookingDateTimeOrderingStrategy strategy;

    @BeforeEach
    void createStrategy() {
        strategy = new BookingDateTimeOrderingStrategy();
    }

    @Test
    void givenNoBooking_whenOrder_thenReturnEmptyList() {
        List<Booking> orderedBookings = strategy.order(List.of());

        assertTrue(orderedBookings.isEmpty());
    }

    @Test
    void givenBookingsNotInDateOrder_whenOrder_thenReturnBookingsOrderedByBookingDateTime() {
        Booking firstBooking = createBooking(ANY_CABIN_TYPE, 1, 1);
        Booking secondBooking = createBooking(ANY_CABIN_TYPE, 2, 3);
        Booking thirdBooking = createBooking(ANY_CABIN_TYPE, 3, 2);

        List<Booking> orderedBookings = strategy.order(List.of(thirdBooking, firstBooking, secondBooking));

        assertEquals(List.of(firstBooking, secondBooking, thirdBooking), orderedBookings);
    }

    @Test
    void givenBookingsWithDifferentNumberOfTravelers_whenOrder_thenNumberOfTravelersIsIgnored() {
        Booking earlierBookingWithOneTraveler = createBooking(ANY_CABIN_TYPE, 1, 1);
        Booking laterBookingWithManyTravelers = createBooking(ANY_CABIN_TYPE, 2, 5);

        List<Booking> orderedBookings = strategy.order(List.of(laterBookingWithManyTravelers, earlierBookingWithOneTraveler));

        assertEquals(List.of(earlierBookingWithOneTraveler, laterBookingWithManyTravelers), orderedBookings);
    }
}
