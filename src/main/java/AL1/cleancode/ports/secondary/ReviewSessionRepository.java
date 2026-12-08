package AL1.cleancode.ports.secondary;

import AL1.cleancode.domain.entities.ReviewSession;
import AL1.cleancode.domain.valueobjects.UserId;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Secondary port for persisting and querying daily review sessions.
 */
public interface ReviewSessionRepository {

    ReviewSession save(ReviewSession session);

    Optional<ReviewSession> findByOwnerAndDate(UserId ownerId, LocalDate date);

    /**
     * Returns the most recent review session strictly before {@code date} for the given owner,
     * used to carry over cards that were proposed but left unreviewed.
     */
    Optional<ReviewSession> findLatestBefore(UserId ownerId, LocalDate date);
}
