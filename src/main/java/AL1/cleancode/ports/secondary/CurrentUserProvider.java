package AL1.cleancode.ports.secondary;

import AL1.cleancode.domain.valueobjects.UserId;

/**
 * Secondary port providing the identifier of the currently authenticated user.
 */
public interface CurrentUserProvider {

    UserId getCurrentUserId();
}
