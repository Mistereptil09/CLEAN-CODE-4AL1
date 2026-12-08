package AL1.cleancode.domain.valueobjects;

/**
 * Conformity outcome of evaluating a measure against a threshold.
 * Domain conditions:
 * - CONFORM: measure satisfies the threshold according to the metric's Comparison rule (deviation = 0).
 * - MINOR_DEVIATION: non-conform with relative deviation <= 20% (card moves down 1 level, minimum LEVEL_1).
 * - MAJOR_DEVIATION: non-conform with relative deviation > 20% (card resets to LEVEL_1).
 */
public enum Conformity {
    CONFORM,
    MINOR_DEVIATION,
    MAJOR_DEVIATION
}
