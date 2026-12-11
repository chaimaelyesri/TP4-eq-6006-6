package uspace.domain.cruise.cabin.attribution.ordering;

import uspace.domain.cruise.booking.Booking;

import java.util.Comparator;
import java.util.List;

public class BookingDateTimeOrderingStrategy implements BookingOrderingStrategy {

    @Override
    public List<Booking> order(List<Booking> bookings) {
        return bookings.stream()
                       .sorted(Comparator.comparing(Booking::getBookingDateTime))
                       .toList();
    }
}
