package AL1.cleancode.domain.policies;

import AL1.cleancode.domain.entities.Card;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calendar-based scheduling strategy: a card at a given level is due on days
 * that are multiples of its level's Fibonacci delay, counted from {@code referenceDate} (Day 1).
 * Cards that have never been reviewed are immediately due; stabilized cards are never due.
 */
public class CalendarSchedulingPolicy implements ReviewSchedulingPolicy {

    private final LocalDate referenceDate;

    public CalendarSchedulingPolicy(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("Reference date must not be null.");
        }
        this.referenceDate = referenceDate;
    }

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
        long dayNumber = ChronoUnit.DAYS.between(referenceDate, date) + 1;
        if (dayNumber < 1) {
            return false;
        }
        int delayInDays = card.getLevel().delayInDays().orElseThrow();
        return dayNumber % delayInDays == 0;
    }
}
