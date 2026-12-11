package uspace.application.cruise.cabin;

import uspace.application.cruise.cabin.dtos.CabinAttributionDto;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;

import java.util.List;

public class CabinAttributionAssembler {

    public CabinAttributionsDto toDto(List<CabinAttribution> cabinAttributions) {
        return new CabinAttributionsDto(cabinAttributions.stream().map(this::toDto).toList());
    }

    private CabinAttributionDto toDto(CabinAttribution cabinAttribution) {
        return new CabinAttributionDto(cabinAttribution.getCabinId().toString(),
                                       cabinAttribution.getBookingId().toString(),
                                       cabinAttribution.getCategory().name());
    }
}
