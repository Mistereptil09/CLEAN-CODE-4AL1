package AL1.cleancode.domain.policies;

import AL1.cleancode.domain.entities.Card;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Schedules a card as due once the Fibonacci delay for its current level
 * has elapsed since its {@code lastReviewDate} (Bonus 1 scheduling strategy).
 * Cards that have never been reviewed are immediately due; stabilized cards are never due.
 */
public class LastReviewDateSchedulingPolicy implements ReviewSchedulingPolicy {

    @Override
    public boolean isDue(Card card, LocalDate date) {
        if (card == null) {
            throw new IllegalArgumentException("Card must not be null.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null.");
        }
        if (card.isStabilized()) {
            return false;
        }
        if (card.getLastReviewDate() == null) {
            return true;
        }
        int delayInDays = card.getLevel().delayInDays().orElseThrow();
        long daysSinceLastReview = ChronoUnit.DAYS.between(card.getLastReviewDate(), date);
        return daysSinceLastReview >= delayInDays;
    }
}
