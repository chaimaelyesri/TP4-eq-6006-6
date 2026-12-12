package uspace.domain.cruise.emergencyShuttle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmergencyShuttleSpecificationTest {

    @Test
    void givenLimitedSpecification_whenAllowsShuttleNumber_thenRespectsMaxCount() {
        EmergencyShuttleSpecification specification =
                new EmergencyShuttleSpecification(EmergencyShuttleType.RESCUE_SHIP, 50, 150_000, 5);

        assertTrue(specification.allowsShuttleNumber(4));
        assertFalse(specification.allowsShuttleNumber(5));
    }

    @Test
    void givenUnlimitedSpecification_whenAllowsShuttleNumber_thenAlwaysAllows() {
        EmergencyShuttleSpecification specification =
                EmergencyShuttleSpecification.unlimited(EmergencyShuttleType.STANDARD_SHUTTLE, 20, 50_000);

        assertTrue(specification.allowsShuttleNumber(1_000_000));
    }
}
