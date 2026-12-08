package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.entities.Card;
import AL1.cleancode.domain.entities.ReviewSession;

import java.time.LocalDate;
import java.util.List;

/**
 * Primary port (use case) starting the daily review session (max 1 per day per user)
 * with due cards and unreviewed cards carried over from the previous session.
 */
public interface StartReviewSession {

    record Result(
            ReviewSession session,
            List<Card> proposedCards
    ) {
    }

    /**
     * Starts a review session for {@code date}, or for today (via Clock) when {@code date} is null.
     */
    Result execute(LocalDate date);
}
