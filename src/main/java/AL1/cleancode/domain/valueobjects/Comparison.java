package AL1.cleancode.domain.valueobjects;

/**
 * Defines how a measured value is compared against a card's threshold.
 * - AT_LEAST: conform when measure >= threshold (e.g. test coverage).
 * - AT_MOST: conform when measure <= threshold (e.g. cyclomatic complexity).
 */
public enum Comparison {
    AT_LEAST,
    AT_MOST;

    public boolean isConform(Measure measure, Threshold threshold) {
        if (measure == null) {
            throw new IllegalArgumentException("Measure must not be null.");
        }
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold must not be null.");
        }
        return switch (this) {
            case AT_LEAST -> measure.value() >= threshold.value();
            case AT_MOST -> measure.value() <= threshold.value();
        };
    }
}
