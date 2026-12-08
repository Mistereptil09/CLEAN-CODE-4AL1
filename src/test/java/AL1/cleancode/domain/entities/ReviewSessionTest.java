package AL1.cleancode.domain.entities;

import AL1.cleancode.domain.valueobjects.Comparison;
import AL1.cleancode.domain.valueobjects.Level;
import AL1.cleancode.domain.valueobjects.Metric;
import AL1.cleancode.domain.valueobjects.Threshold;
import AL1.cleancode.domain.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ReviewSession")
class ReviewSessionTest {

    private static final UserId OWNER = new UserId("dev-1");
    private static final UserId OTHER_USER = new UserId("dev-2");
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 10);
    private static final Metric METRIC = new Metric("TEST_COVERAGE", "Couverture", "%", Comparison.AT_LEAST);

    private Card activeCard(UserId owner) {
        return Card.create(UUID.randomUUID(), owner, "src/Service.java", METRIC, new Threshold(80), Set.of());
    }

    @Nested
    @DisplayName("Object creation")
    class Creation {

        @Test
        void shouldStartSessionWithValidProposedCards() {
            Card card = activeCard(OWNER);
            ReviewSession session = ReviewSession.start(UUID.randomUUID(), OWNER, TODAY, List.of(card));

            assertEquals(TODAY, session.getDate());
            assertEquals(Set.of(card.getId()), session.getProposedCardIds());
            assertTrue(session.getReviewedCardIds().isEmpty());
        }

        @Test
        void shouldRejectCardOwnedByAnotherUser() {
            Card foreignCard = activeCard(OTHER_USER);

            assertThrows(IllegalArgumentException.class, () ->
                    ReviewSession.start(UUID.randomUUID(), OWNER, TODAY, List.of(foreignCard)));
        }

        @Test
        void shouldRejectStabilizedCard() {
            Card stabilized = new Card(
                    UUID.randomUUID(), OWNER, "src/Service.java", METRIC,
                    new Threshold(80), Level.STABILIZED, Set.of(), TODAY.minusDays(1)
            );

            assertThrows(IllegalArgumentException.class, () ->
                    ReviewSession.start(UUID.randomUUID(), OWNER, TODAY, List.of(stabilized)));
        }

        @Test
        void shouldRejectReviewedCardNotInProposedCards() {
            UUID proposedId = UUID.randomUUID();
            UUID unknownId = UUID.randomUUID();

            assertThrows(IllegalArgumentException.class, () ->
                    new ReviewSession(UUID.randomUUID(), OWNER, TODAY, Set.of(proposedId), Set.of(unknownId)));
        }
    }

    @Nested
    @DisplayName("Review tracking")
    class Tracking {

        @Test
        void shouldMarkProposedCardAsReviewedAndComputeUnreviewedIds() {
            Card card1 = activeCard(OWNER);
            Card card2 = activeCard(OWNER);
            ReviewSession session = ReviewSession.start(UUID.randomUUID(), OWNER, TODAY, List.of(card1, card2));

            session.markReviewed(card1.getId());

            assertTrue(session.isCardReviewed(card1.getId()));
            assertFalse(session.isCardReviewed(card2.getId()));
            assertEquals(Set.of(card2.getId()), session.unreviewedCardIds());
        }

        @Test
        void shouldRejectMarkingUnknownOrAlreadyReviewedCard() {
            Card card = activeCard(OWNER);
            ReviewSession session = ReviewSession.start(UUID.randomUUID(), OWNER, TODAY, List.of(card));

            assertThrows(IllegalArgumentException.class, () -> session.markReviewed(UUID.randomUUID()));

            session.markReviewed(card.getId());
            assertThrows(IllegalStateException.class, () -> session.markReviewed(card.getId()));
        }
    }
}
