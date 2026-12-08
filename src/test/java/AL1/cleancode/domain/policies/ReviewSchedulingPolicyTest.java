package AL1.cleancode.domain.policies;

import AL1.cleancode.domain.entities.Card;
import AL1.cleancode.domain.valueobjects.Comparison;
import AL1.cleancode.domain.valueobjects.Level;
import AL1.cleancode.domain.valueobjects.Metric;
import AL1.cleancode.domain.valueobjects.Threshold;
import AL1.cleancode.domain.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ReviewSchedulingPolicy")
class ReviewSchedulingPolicyTest {

    private static final UserId OWNER = new UserId("dev-1");
    private static final Metric METRIC = new Metric("TEST_COVERAGE", "Couverture", "%", Comparison.AT_LEAST);
    private static final LocalDate DAY_1 = LocalDate.of(2026, 3, 1);

    private Card cardAt(Level level, LocalDate lastReviewDate) {
        return new Card(UUID.randomUUID(), OWNER, "src/Service.java", METRIC, new Threshold(80), level, Set.of(), lastReviewDate);
    }

    @Nested
    @DisplayName("Policy creation & argument checks")
    class Creation {

        @Test
        void shouldRejectNullReferenceDateInCalendarPolicy() {
            assertThrows(IllegalArgumentException.class, () -> new CalendarSchedulingPolicy(null));
        }

        @Test
        void shouldRejectNullCardOrDate() {
            ReviewSchedulingPolicy policy = new LastReviewDateSchedulingPolicy();
            Card card = cardAt(Level.LEVEL_1, null);

            assertThrows(IllegalArgumentException.class, () -> policy.isDue(null, DAY_1));
            assertThrows(IllegalArgumentException.class, () -> policy.isDue(card, null));
        }
    }

    @Nested
    @DisplayName("LastReviewDateSchedulingPolicy (Bonus 1)")
    class LastReviewDatePolicyTests {

        private final ReviewSchedulingPolicy policy = new LastReviewDateSchedulingPolicy();

        @Test
        void shouldAlwaysBeDueWhenNeverReviewedAndNeverDueWhenStabilized() {
            assertTrue(policy.isDue(cardAt(Level.LEVEL_1, null), DAY_1));
            assertFalse(policy.isDue(cardAt(Level.STABILIZED, DAY_1), DAY_1.plusDays(100)));
        }

        @Test
        void shouldBeDueOnlyAfterFullFibonacciDelaySinceLastReview() {
            Card level3 = cardAt(Level.LEVEL_3, DAY_1); // delay = 3 days

            assertFalse(policy.isDue(level3, DAY_1.plusDays(2)));
            assertTrue(policy.isDue(level3, DAY_1.plusDays(3)));
            assertTrue(policy.isDue(level3, DAY_1.plusDays(5)));
        }
    }

    @Nested
    @DisplayName("CalendarSchedulingPolicy")
    class CalendarPolicyTests {

        private final ReviewSchedulingPolicy policy = new CalendarSchedulingPolicy(DAY_1);

        @Test
        void shouldMatchCalendarMultiplesOfLevelDelay() {
            Card level3 = cardAt(Level.LEVEL_3, DAY_1); // delay = 3 -> due on Day 3, 6, 9...

            assertFalse(policy.isDue(level3, DAY_1.plusDays(1))); // Day 2
            assertTrue(policy.isDue(level3, DAY_1.plusDays(2)));  // Day 3
            assertFalse(policy.isDue(level3, DAY_1.plusDays(3))); // Day 4
            assertTrue(policy.isDue(level3, DAY_1.plusDays(5)));  // Day 6
        }

        @Test
        void shouldNeverBeDueWhenStabilized() {
            assertFalse(policy.isDue(cardAt(Level.STABILIZED, DAY_1), DAY_1.plusDays(2)));
        }
    }
}
