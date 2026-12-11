package uspace.domain.cruise.cabin.attribution.ordering;

import uspace.domain.cruise.cabin.attribution.CabinAttributionCriteria;

public class BookingOrderingStrategyFactory {

    public BookingOrderingStrategy create(CabinAttributionCriteria criteria) {
        return switch (criteria) {
            case BOOKING_DATE_TIME -> new BookingDateTimeOrderingStrategy();
            case TRAVELERS -> new TravelersCountOrderingStrategy();
        };
    }
}
