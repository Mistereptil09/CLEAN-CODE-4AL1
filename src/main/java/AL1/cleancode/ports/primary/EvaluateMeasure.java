package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.valueobjects.Evaluation;

import java.util.UUID;

/**
 * Primary port (use case) evaluating a measured value against a card's threshold
 * without mutating the card's state.
 */
public interface EvaluateMeasure {

    Evaluation execute(UUID cardId, double measuredValue);
}
