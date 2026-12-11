package uspace.application.cruise.cabin;

import jakarta.inject.Inject;
import uspace.application.cruise.cabin.dtos.CabinAttributionsDto;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.cabin.CabinRegistry;
import uspace.domain.cruise.cabin.Cabins;
import uspace.domain.cruise.cabin.attribution.CabinAttribution;
import uspace.domain.cruise.cabin.attribution.CabinAttributionCriteria;
import uspace.domain.cruise.cabin.attribution.ordering.BookingOrderingStrategy;
import uspace.domain.cruise.cabin.attribution.ordering.BookingOrderingStrategyFactory;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.util.List;

public class CabinService {
    private final CruiseRepository cruiseRepository;
    private final CabinRegistry cabinRegistry;
    private final BookingOrderingStrategyFactory bookingOrderingStrategyFactory;
    private final CabinAttributionAssembler cabinAttributionAssembler;

    @Inject
    public CabinService(CruiseRepository cruiseRepository, CabinRegistry cabinRegistry,
                        BookingOrderingStrategyFactory bookingOrderingStrategyFactory,
                        CabinAttributionAssembler cabinAttributionAssembler) {
        this.cruiseRepository = cruiseRepository;
        this.cabinRegistry = cabinRegistry;
        this.bookingOrderingStrategyFactory = bookingOrderingStrategyFactory;
        this.cabinAttributionAssembler = cabinAttributionAssembler;
    }

    public CabinAttributionsDto getCabinAttributions(String cruiseId, String criteria) {
        Cruise cruise = cruiseRepository.findById(new CruiseId(cruiseId));
        if (cruise == null) {
            throw new CruiseNotFoundException();
        }

        CabinAttributionCriteria attributionCriteria = CabinAttributionCriteria.fromString(criteria);
        BookingOrderingStrategy bookingOrderingStrategy = bookingOrderingStrategyFactory.create(attributionCriteria);
        Cabins cabins = cabinRegistry.findAllCabins();

        List<CabinAttribution> cabinAttributions = cruise.attributeCabins(cabins, bookingOrderingStrategy);
        return cabinAttributionAssembler.toDto(cabinAttributions);
    }
}
