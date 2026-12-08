package AL1.cleancode.domain.policies;

import AL1.cleancode.domain.entities.Card;

import java.time.LocalDate;

/**
 * Domain policy determining whether a review card is due for review on a given date.
 */
public interface ReviewSchedulingPolicy {

    boolean isDue(Card card, LocalDate date);
}
