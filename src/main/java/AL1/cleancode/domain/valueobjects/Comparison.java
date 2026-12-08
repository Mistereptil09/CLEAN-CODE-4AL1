package AL1.cleancode.domain.valueobjects;

/**
 * Defines how a measured value is compared against a card's threshold.
 * Domain conditions (behavior to be implemented in evaluation logic):
 * - AT_LEAST: conform when measure >= threshold (e.g. test coverage).
 * - AT_MOST: conform when measure <= threshold (e.g. cyclomatic complexity).
 */
public enum Comparison {
    AT_LEAST,
    AT_MOST
}
