package AL1.cleancode.domain.valueobjects;

import java.util.OptionalInt;

/**
 * Spaced review level of a card and its associated Fibonacci review delay in days.
 * Domain conditions (transitions to be implemented in domain behavior):
 * - New cards always start at LEVEL_1.
 * - CONFORM review advances to the next level; LEVEL_6 becomes STABILIZED and exits the review system.
 * - MINOR_DEVIATION (<= 20%) moves back one level (minimum LEVEL_1).
 * - MAJOR_DEVIATION (> 20%) resets the card to LEVEL_1.
 */
public enum Level {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(5),
    LEVEL_5(8),
    LEVEL_6(13),
    STABILIZED(null);

    private final Integer delayInDays;

    Level(Integer delayInDays) {
        if (delayInDays != null && delayInDays <= 0) {
            throw new IllegalArgumentException("Review delay must be strictly positive.");
        }
        this.delayInDays = delayInDays;
    }

    /**
     * Returns the delay in days before the next review, or empty for STABILIZED cards.
     */
    public OptionalInt delayInDays() {
        return delayInDays == null ? OptionalInt.empty() : OptionalInt.of(delayInDays);
    }
}
