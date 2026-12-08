package AL1.cleancode.domain.entities;

import AL1.cleancode.domain.valueobjects.UserId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Daily review session tracking the session date, the IDs of cards proposed for review,
 * and the subset of card IDs that have been reviewed during this session.
 * Domain conditions (behaviors to be implemented later):
 * - At most one review session can be started per day per user (enforced at use-case/repository level).
 * - Cards are referenced by UUID to keep aggregate boundaries decoupled from Card; the StartReviewSession
 *   use case (via CardRepository) ensures proposed cards belong to ownerId and are not STABILIZED.
 * - Only cards proposed in the session can be marked as reviewed.
 * - Cards proposed in this session that remain unreviewed must be re-proposed in the next session.
 */
public class ReviewSession {

    private final UUID id;
    private final UserId ownerId;
    private final LocalDate date;
    private final Set<UUID> proposedCardIds;
    private final Set<UUID> reviewedCardIds;

    public ReviewSession(
            UUID id,
            UserId ownerId,
            LocalDate date,
            Set<UUID> proposedCardIds,
            Set<UUID> reviewedCardIds
    ) {
        if (id == null) {
            throw new IllegalArgumentException("ReviewSession id must not be null.");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("ReviewSession ownerId must not be null.");
        }
        if (date == null) {
            throw new IllegalArgumentException("ReviewSession date must not be null.");
        }
        if (proposedCardIds == null) {
            throw new IllegalArgumentException("ReviewSession proposedCardIds must not be null.");
        }
        if (reviewedCardIds == null) {
            throw new IllegalArgumentException("ReviewSession reviewedCardIds must not be null.");
        }

        Set<UUID> validatedProposedIds = new LinkedHashSet<>();
        for (UUID cardId : proposedCardIds) {
            if (cardId == null) {
                throw new IllegalArgumentException("ReviewSession proposedCardIds must not contain null entries.");
            }
            validatedProposedIds.add(cardId);
        }

        Set<UUID> validatedReviewedIds = new LinkedHashSet<>();
        for (UUID reviewedId : reviewedCardIds) {
            if (reviewedId == null) {
                throw new IllegalArgumentException("ReviewSession reviewedCardIds must not contain null entries.");
            }
            if (!validatedProposedIds.contains(reviewedId)) {
                throw new IllegalArgumentException("Reviewed card must be part of the session's proposed cards.");
            }
            validatedReviewedIds.add(reviewedId);
        }

        this.id = id;
        this.ownerId = ownerId;
        this.date = date;
        this.proposedCardIds = Collections.unmodifiableSet(validatedProposedIds);
        this.reviewedCardIds = new LinkedHashSet<>(validatedReviewedIds);
    }

    /**
     * Factory for starting a new daily review session from a collection of candidate cards.
     * Validates ownership and excludes stabilized cards before storing their IDs.
     */
    public static ReviewSession start(
            UUID id,
            UserId ownerId,
            LocalDate date,
            Collection<Card> proposedCards
    ) {
        if (ownerId == null) {
            throw new IllegalArgumentException("ReviewSession ownerId must not be null.");
        }
        if (proposedCards == null) {
            throw new IllegalArgumentException("ReviewSession proposedCards must not be null.");
        }

        Set<UUID> proposedIds = new LinkedHashSet<>();
        for (Card card : proposedCards) {
            if (card == null) {
                throw new IllegalArgumentException("ReviewSession proposedCards must not contain null entries.");
            }
            if (!ownerId.equals(card.getOwnerId())) {
                throw new IllegalArgumentException("All proposed cards must belong to the session owner.");
            }
            if (card.isStabilized()) {
                throw new IllegalArgumentException("Stabilized cards cannot be proposed in a review session.");
            }
            proposedIds.add(card.getId());
        }

        return new ReviewSession(id, ownerId, date, proposedIds, Set.of());
    }

    public boolean containsProposedCard(UUID cardId) {
        return cardId != null && proposedCardIds.contains(cardId);
    }

    public boolean isCardReviewed(UUID cardId) {
        return cardId != null && reviewedCardIds.contains(cardId);
    }

    public void markReviewed(UUID cardId) {
        if (cardId == null) {
            throw new IllegalArgumentException("Reviewed card id must not be null.");
        }
        if (!proposedCardIds.contains(cardId)) {
            throw new IllegalArgumentException("Card was not proposed in this review session.");
        }
        if (reviewedCardIds.contains(cardId)) {
            throw new IllegalStateException("Card has already been reviewed in this session.");
        }
        reviewedCardIds.add(cardId);
    }

    public Set<UUID> unreviewedCardIds() {
        Set<UUID> unreviewed = new LinkedHashSet<>(proposedCardIds);
        unreviewed.removeAll(reviewedCardIds);
        return Collections.unmodifiableSet(unreviewed);
    }

    public UUID getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public Set<UUID> getProposedCardIds() {
        return proposedCardIds;
    }

    public Set<UUID> getReviewedCardIds() {
        return Collections.unmodifiableSet(reviewedCardIds);
    }

    // check equality by id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReviewSession other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
