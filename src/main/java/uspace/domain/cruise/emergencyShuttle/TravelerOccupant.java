package uspace.domain.cruise.emergencyShuttle;

import uspace.domain.cruise.booking.traveler.Traveler;

public class TravelerOccupant implements EmergencyShuttleOccupant {
    private final Traveler traveler;

    public TravelerOccupant(Traveler traveler) {
        this.traveler = traveler;
    }

    @Override
    public void boardOn(EmergencyShuttle shuttle) {
        shuttle.board(traveler);
    }
}
