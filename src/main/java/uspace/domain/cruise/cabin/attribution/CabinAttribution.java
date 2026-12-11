package uspace.domain.cruise.cabin.attribution;

import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.cabin.Cabin;
import uspace.domain.cruise.cabin.CabinId;
import uspace.domain.cruise.cabin.CabinType;

public class CabinAttribution {
    private final Cabin cabin;
    private final BookingId bookingId;

    public CabinAttribution(Cabin cabin, BookingId bookingId) {
        this.cabin = cabin;
        this.bookingId = bookingId;
    }

    public CabinId getCabinId() {
        return cabin.getId();
    }

    public CabinType getCategory() {
        return cabin.getCategory();
    }

    public BookingId getBookingId() {
        return bookingId;
    }
}
