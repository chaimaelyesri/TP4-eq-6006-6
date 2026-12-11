package uspace.domain.cruise.cabin.attribution.ordering;

import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.dateTime.CruiseDateTime;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public class BookingTestFactory {
    private static final LocalDateTime ANY_BASE_BOOKING_DATE_TIME = LocalDateTime.of(2084, 1, 1, 12, 0);

    public static Booking createBooking(CabinType cabinType, int bookingDayOffset, int numberOfTravelers) {
        List<Traveler> travelers = new ArrayList<>();
        for (int i = 0; i < numberOfTravelers; i++) {
            travelers.add(mock(Traveler.class));
        }
        CruiseDateTime bookingDateTime = new CruiseDateTime(ANY_BASE_BOOKING_DATE_TIME.plusDays(bookingDayOffset));
        return new Booking(new BookingId(), travelers, cabinType, bookingDateTime);
    }
}
