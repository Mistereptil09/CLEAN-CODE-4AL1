package AL1.cleancode.domain.valueobjects;

/**
 * Lightweight owner identifier decoupling the Review domain from Authentication.
 * Domain note: no authentication behavior is implemented here; this value object
 * only identifies the owner of cards and review sessions.
 */
public record UserId(String value) {
    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("UserId must not be null or blank.");
        }
    }
}
