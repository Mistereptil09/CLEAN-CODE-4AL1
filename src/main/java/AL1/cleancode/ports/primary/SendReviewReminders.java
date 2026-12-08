package AL1.cleancode.ports.primary;

/**
 * Design-only primary port (use case) triggered by a scheduler to send daily review reminders.
 * Anticipated in the architecture per project requirements; no concrete implementation is required yet.
 */
public interface SendReviewReminders {

    void execute();
}
