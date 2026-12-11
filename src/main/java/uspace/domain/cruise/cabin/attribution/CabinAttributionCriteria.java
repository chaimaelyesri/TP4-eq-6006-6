package uspace.domain.cruise.cabin.attribution;

import uspace.domain.cruise.cabin.attribution.exceptions.InvalidCabinAttributionCriteriaException;

public enum CabinAttributionCriteria {
    BOOKING_DATE_TIME("bookingDateTime"),
    TRAVELERS("travelers");

    private final String criteria;

    CabinAttributionCriteria(String criteria) {
        this.criteria = criteria;
    }

    public static CabinAttributionCriteria fromString(String criteria) {
        for (CabinAttributionCriteria attributionCriteria : CabinAttributionCriteria.values()) {
            if (attributionCriteria.criteria.equals(criteria)) {
                return attributionCriteria;
            }
        }

        throw new InvalidCabinAttributionCriteriaException();
    }
}
