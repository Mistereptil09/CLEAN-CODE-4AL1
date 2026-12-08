package AL1.cleancode.ports.secondary;

import AL1.cleancode.domain.valueobjects.UserId;

/**
 * Design-only secondary port for sending scheduled review reminders to users.
 */
public interface NotificationPort {

    void sendReviewReminder(UserId userId, int dueCardCount);
}
