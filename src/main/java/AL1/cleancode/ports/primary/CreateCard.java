package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.entities.Card;

import java.util.Set;

/**
 * Primary port (use case) creating a new review card at LEVEL_1 for the current user.
 */
public interface CreateCard {

    record Command(
            String module,
            String metricCode,
            double threshold,
            Set<String> tags
    ) {
    }

    Card execute(Command command);
}
