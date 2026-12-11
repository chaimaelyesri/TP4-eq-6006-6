package uspace.domain.cruise.cabin.attribution.ordering;

import uspace.domain.cruise.booking.Booking;

import java.util.List;

public interface BookingOrderingStrategy {
    List<Booking> order(List<Booking> bookings);
}
