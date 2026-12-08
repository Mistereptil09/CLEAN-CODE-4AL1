package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.entities.Card;
import AL1.cleancode.domain.valueobjects.Evaluation;
import AL1.cleancode.domain.valueobjects.Level;

import java.util.UUID;

/**
 * Primary port (use case) recording a card review (with optional waiver)
 * in the current daily session and updating the card's level.
 */
public interface ReviewCard {

    record Command(
            UUID cardId,
            double measuredValue,
            boolean forceConformity
    ) {
    }

    record Outcome(
            Card card,
            Evaluation evaluation,
            Level previousLevel,
            boolean waived
    ) {
    }

    Outcome execute(Command command);
}
