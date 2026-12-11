package uspace.domain.cruise.cabin;

import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cabins {
    private final List<Cabin> cabinsInAttributionPriority;

    public Cabins(List<Cabin> cabinsInAttributionPriority) {
        this.cabinsInAttributionPriority = cabinsInAttributionPriority;
    }

    public List<CabinAttribution> attribute(List<Booking> orderedBookings) {
        List<CabinAttribution> attributions = new ArrayList<>();
        for (CabinType cabinType : CabinType.values()) {
            attributions.addAll(attributeCabinsOfType(cabinType, orderedBookings));
        }
        return attributions;
    }

    private List<CabinAttribution> attributeCabinsOfType(CabinType cabinType, List<Booking> orderedBookings) {
        Iterator<Booking> bookingsOfType = orderedBookings.stream()
                                                          .filter(booking -> booking.isOfCabinType(cabinType))
                                                          .iterator();
        List<CabinAttribution> attributions = new ArrayList<>();
        for (Cabin cabin : findCabinsOfType(cabinType)) {
            if (!bookingsOfType.hasNext()) {
                break;
            }
            attributions.add(new CabinAttribution(cabin, bookingsOfType.next().getId()));
        }
        return attributions;
    }

    private List<Cabin> findCabinsOfType(CabinType cabinType) {
        return cabinsInAttributionPriority.stream().filter(cabin -> cabin.isOfCategory(cabinType)).toList();
    }
}
