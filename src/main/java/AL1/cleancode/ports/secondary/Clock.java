package AL1.cleancode.ports.secondary;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Secondary port abstracting the current date and time to enable deterministic testing.
 */
public interface Clock {

    LocalDate today();

    LocalTime currentTime();
}
