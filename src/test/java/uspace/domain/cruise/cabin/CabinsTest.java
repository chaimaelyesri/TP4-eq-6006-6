package uspace.domain.cruise.cabin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uspace.domain.cruise.cabin.attribution.ordering.BookingTestFactory.createBooking;

class CabinsTest {
    private static final Cabin STANDARD_A1 = new Cabin(new CabinId("A1"), CabinType.STANDARD);
    private static final Cabin STANDARD_A2 = new Cabin(new CabinId("A2"), CabinType.STANDARD);
    private static final Cabin STANDARD_B1 = new Cabin(new CabinId("B1"), CabinType.STANDARD);
    private static final Cabin DELUXE_K1 = new Cabin(new CabinId("K1"), CabinType.DELUXE);
    private static final Cabin SUITE_R1 = new Cabin(new CabinId("R1"), CabinType.SUITE);
    private Cabins cabins;

    @BeforeEach
    void createCabins() {
        cabins = new Cabins(List.of(STANDARD_A1, DELUXE_K1, STANDARD_A2, SUITE_R1, STANDARD_B1));
    }

    @Test
    void givenNoBooking_whenAttribute_thenReturnNoAttribution() {
        List<CabinAttribution> attributions = cabins.attribute(List.of());

        assertTrue(attributions.isEmpty());
    }

    @Test
    void givenOrderedBookings_whenAttribute_thenCabinsAreAttributedInPriorityOrder() {
        Booking firstBooking = createBooking(CabinType.STANDARD, 1, 1);
        Booking secondBooking = createBooking(CabinType.STANDARD, 2, 1);
        Booking thirdBooking = createBooking(CabinType.STANDARD, 3, 1);

        List<CabinAttribution> attributions = cabins.attribute(List.of(firstBooking, secondBooking, thirdBooking));

        assertEquals(List.of("A1", "A2", "B1"), cabinIdsOf(attributions));
        assertEquals(List.of(firstBooking.getId(), secondBooking.getId(), thirdBooking.getId()), bookingIdsOf(attributions));
    }

    @Test
    void givenBookingsOfDifferentCabinTypes_whenAttribute_thenCabinCategoryIsRespected() {
        Booking suiteBooking = createBooking(CabinType.SUITE, 1, 1);
        Booking standardBooking = createBooking(CabinType.STANDARD, 2, 1);
        Booking deluxeBooking = createBooking(CabinType.DELUXE, 3, 1);

        List<CabinAttribution> attributions = cabins.attribute(List.of(suiteBooking, standardBooking, deluxeBooking));

        assertEquals(3, attributions.size());
        assertAttribution(attributions, "A1", standardBooking.getId(), CabinType.STANDARD);
        assertAttribution(attributions, "K1", deluxeBooking.getId(), CabinType.DELUXE);
        assertAttribution(attributions, "R1", suiteBooking.getId(), CabinType.SUITE);
    }

    @Test
    void givenLessBookingsThanCabins_whenAttribute_thenUnattributedCabinsAreNotReturned() {
        Booking standardBooking = createBooking(CabinType.STANDARD, 1, 1);

        List<CabinAttribution> attributions = cabins.attribute(List.of(standardBooking));

        assertEquals(List.of("A1"), cabinIdsOf(attributions));
    }

    @Test
    void givenMoreBookingsThanCabinsOfType_whenAttribute_thenOnlyAvailableCabinsAreAttributed() {
        Booking firstSuiteBooking = createBooking(CabinType.SUITE, 1, 1);
        Booking secondSuiteBooking = createBooking(CabinType.SUITE, 2, 1);

        List<CabinAttribution> attributions = cabins.attribute(List.of(firstSuiteBooking, secondSuiteBooking));

        assertEquals(List.of("R1"), cabinIdsOf(attributions));
        assertEquals(List.of(firstSuiteBooking.getId()), bookingIdsOf(attributions));
    }

    private void assertAttribution(List<CabinAttribution> attributions, String cabinId, BookingId bookingId, CabinType category) {
        CabinAttribution attribution = attributions.stream()
                                                   .filter(a -> a.getCabinId().equals(new CabinId(cabinId)))
                                                   .findFirst()
                                                   .orElseThrow();
        assertEquals(bookingId, attribution.getBookingId());
        assertEquals(category, attribution.getCategory());
    }

    private List<String> cabinIdsOf(List<CabinAttribution> attributions) {
        return attributions.stream().map(attribution -> attribution.getCabinId().toString()).toList();
    }

    private List<BookingId> bookingIdsOf(List<CabinAttribution> attributions) {
        return attributions.stream().map(CabinAttribution::getBookingId).toList();
    }
}
