package uspace.configuration;

import uspace.domain.cruise.booking.traveler.TravelerCategory;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleFleet;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleSpecification;
import uspace.domain.cruise.emergencyShuttle.EmergencyShuttleType;
import uspace.domain.cruise.oxygen.Oxygen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigurationsAllCruises {
    public static final Oxygen CREW_MEMBER_OXYGEN_CONSUMPTION_PER_MINUTE = new Oxygen(250);
    public static final Map<TravelerCategory, Oxygen> TRAVELERS_OXYGEN_CONSUMPTION_PER_MINUTE =
            new HashMap<>(Map.of(
                TravelerCategory.ADULT, new Oxygen(250),
                TravelerCategory.CHILD, new Oxygen(150),
                TravelerCategory.SENIOR, new Oxygen(300)));

    public static final int RESCUE_SHIP_CAPACITY = 50;
    public static final int RESCUE_SHIP_COST = 150_000;
    public static final int RESCUE_SHIP_COUNT = 5;
    public static final int STANDARD_SHUTTLE_CAPACITY = 20;
    public static final int STANDARD_SHUTTLE_COST = 50_000;

    public static final EmergencyShuttleFleet EMERGENCY_SHUTTLE_FLEET = new EmergencyShuttleFleet(List.of(
            new EmergencyShuttleSpecification(EmergencyShuttleType.RESCUE_SHIP, RESCUE_SHIP_CAPACITY, RESCUE_SHIP_COST,
                                              RESCUE_SHIP_COUNT),
            EmergencyShuttleSpecification.unlimited(EmergencyShuttleType.STANDARD_SHUTTLE, STANDARD_SHUTTLE_CAPACITY,
                                                    STANDARD_SHUTTLE_COST)));
}
