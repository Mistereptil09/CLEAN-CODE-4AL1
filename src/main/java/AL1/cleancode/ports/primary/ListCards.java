package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.entities.Card;

import java.util.List;
import java.util.Set;

/**
 * Primary port (use case) listing review cards for the current user,
 * optionally filtered to cards matching at least one of the given tags.
 */
public interface ListCards {

    List<Card> execute(Set<String> tags);
}
