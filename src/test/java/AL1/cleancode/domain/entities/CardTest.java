package AL1.cleancode.domain.entities;

import AL1.cleancode.domain.valueobjects.Comparison;
import AL1.cleancode.domain.valueobjects.Conformity;
import AL1.cleancode.domain.valueobjects.Evaluation;
import AL1.cleancode.domain.valueobjects.Level;
import AL1.cleancode.domain.valueobjects.Measure;
import AL1.cleancode.domain.valueobjects.Metric;
import AL1.cleancode.domain.valueobjects.Threshold;
import AL1.cleancode.domain.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Card")
class CardTest {

    private static final UserId OWNER = new UserId("dev-1");
    private static final Metric COMPLEXITY = new Metric(
            "CYCLOMATIC_COMPLEXITY",
            "Complexité cyclomatique maximale",
            "",
            Comparison.AT_MOST
    );

    @Nested
    @DisplayName("Object creation")
    class Creation {

        @Test
        void shouldCreateNewCardAtLevel1WithNullLastReviewDate() {
            UUID id = UUID.randomUUID();
            Card card = Card.create(id, OWNER, "src/OrderService.java", COMPLEXITY, new Threshold(10), Set.of("back"));

            assertEquals(id, card.getId());
            assertEquals(OWNER, card.getOwnerId());
            assertEquals(Level.LEVEL_1, card.getLevel());
            assertNull(card.getLastReviewDate());
            assertEquals(Set.of("back"), card.getTags());
        }

        @Test
        void shouldAllowEmptyTagsSet() {
            Card card = Card.create(UUID.randomUUID(), OWNER, "src/OrderService.java", COMPLEXITY, new Threshold(10), Set.of());
            assertTrue(card.getTags().isEmpty());
        }

        @Test
        void shouldRejectInvalidFieldsAtCreation() {
            UUID id = UUID.randomUUID();
            Threshold threshold = new Threshold(10);

            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(null, OWNER, "src/A.java", COMPLEXITY, threshold, Set.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, null, "src/A.java", COMPLEXITY, threshold, Set.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, OWNER, "  ", COMPLEXITY, threshold, Set.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, OWNER, "src/A.java", null, threshold, Set.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, OWNER, "src/A.java", COMPLEXITY, null, Set.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, OWNER, "src/A.java", COMPLEXITY, threshold, null));
            assertThrows(IllegalArgumentException.class, () ->
                    Card.create(id, OWNER, "src/A.java", COMPLEXITY, threshold, Set.of("back", " ")));
        }
    }

    @Nested
    @DisplayName("Evaluation & Review")
    class EvaluationAndReview {

        @Test
        void shouldEvaluateWithoutMutatingCard() {
            Card card = Card.create(UUID.randomUUID(), OWNER, "src/A.java", COMPLEXITY, new Threshold(10), Set.of());

            Evaluation evaluation = card.evaluate(new Measure(8));

            assertEquals(Conformity.CONFORM, evaluation.conformity());
            assertEquals(Level.LEVEL_1, card.getLevel());
            assertNull(card.getLastReviewDate());
        }

        @Test
        void shouldAdvanceLevelAndSetDateOnConformReview() {
            Card card = Card.create(UUID.randomUUID(), OWNER, "src/A.java", COMPLEXITY, new Threshold(10), Set.of());
            LocalDate today = LocalDate.of(2026, 3, 10);

            Evaluation evaluation = card.review(new Measure(9), false, today);

            assertEquals(Conformity.CONFORM, evaluation.conformity());
            assertEquals(Level.LEVEL_2, card.getLevel());
            assertEquals(today, card.getLastReviewDate());
        }

        @Test
        void shouldAdvanceLevelOnWaiverWhileKeepingObjectiveEvaluation() {
            Card card = new Card(
                    UUID.randomUUID(), OWNER, "src/A.java", COMPLEXITY,
                    new Threshold(10), Level.LEVEL_3, Set.of(), LocalDate.of(2026, 3, 1)
            );
            LocalDate today = LocalDate.of(2026, 3, 10);

            Evaluation evaluation = card.review(new Measure(15), true, today);

            assertEquals(Conformity.MAJOR_DEVIATION, evaluation.conformity());
            assertEquals(Level.LEVEL_4, card.getLevel());
            assertEquals(today, card.getLastReviewDate());
        }

        @Test
        void shouldRejectReviewingStabilizedCard() {
            Card stabilized = new Card(
                    UUID.randomUUID(), OWNER, "src/A.java", COMPLEXITY,
                    new Threshold(10), Level.STABILIZED, Set.of(), LocalDate.of(2026, 3, 1)
            );

            assertThrows(IllegalStateException.class, () ->
                    stabilized.review(new Measure(5), false, LocalDate.of(2026, 3, 2)));
        }

        @Test
        void shouldMatchAnyQueriedTag() {
            Card card = Card.create(UUID.randomUUID(), OWNER, "src/A.java", COMPLEXITY, new Threshold(10), Set.of("back", "domain"));

            assertTrue(card.hasAnyTag(Set.of("front", "domain")));
            assertFalse(card.hasAnyTag(Set.of("front")));
        }
    }
}
