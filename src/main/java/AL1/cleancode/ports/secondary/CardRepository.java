package AL1.cleancode.ports.secondary;

import AL1.cleancode.domain.entities.Card;
import AL1.cleancode.domain.valueobjects.UserId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Secondary port for persisting and querying review cards.
 */
public interface CardRepository {

    Card save(Card card);

    Optional<Card> findById(UUID cardId);

    List<Card> findByOwner(UserId ownerId);
}
