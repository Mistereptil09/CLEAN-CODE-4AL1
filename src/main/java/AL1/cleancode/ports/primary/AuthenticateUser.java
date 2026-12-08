package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.valueobjects.UserId;

/**
 * Design-only primary port (use case) for authenticating a user.
 * Anticipated in the architecture per project requirements; no concrete implementation is required yet.
 */
public interface AuthenticateUser {

    UserId execute(String username, String password);
}
