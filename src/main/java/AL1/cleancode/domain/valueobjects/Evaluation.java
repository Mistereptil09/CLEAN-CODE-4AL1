package AL1.cleancode.domain.valueobjects;

/**
 * Outcome of comparing a recorded Measure against a card's Threshold.
 * Domain conditions:
 * - When the measure satisfies the threshold (according to comparison), deviationRate is 0 and conformity is CONFORM.
 * - Otherwise, deviationRate = |measure - threshold| / threshold.
 * - deviationRate <= 0.20 (20%) => MINOR_DEVIATION; deviationRate > 0.20 => MAJOR_DEVIATION.
 */
public record Evaluation(
        Measure measure,
        Threshold threshold,
        Comparison comparison,
        double deviationRate,
        Conformity conformity
) {
    public static final double MINOR_DEVIATION_MAX_RATE = 0.20;

    public Evaluation {
        if (measure == null) {
            throw new IllegalArgumentException("Evaluation measure must not be null.");
        }
        if (threshold == null) {
            throw new IllegalArgumentException("Evaluation threshold must not be null.");
        }
        if (comparison == null) {
            throw new IllegalArgumentException("Evaluation comparison must not be null.");
        }
        if (!Double.isFinite(deviationRate) || deviationRate < 0) {
            throw new IllegalArgumentException("Deviation rate must be a finite number greater than or equal to 0.");
        }
        if (conformity == null) {
            throw new IllegalArgumentException("Evaluation conformity must not be null.");
        }
        if (conformity == Conformity.CONFORM && deviationRate != 0.0) {
            throw new IllegalArgumentException("A CONFORM evaluation must have a deviation rate of 0.");
        }
        if (conformity == Conformity.MINOR_DEVIATION && (deviationRate <= 0.0 || deviationRate > MINOR_DEVIATION_MAX_RATE)) {
            throw new IllegalArgumentException("A MINOR_DEVIATION evaluation must have a deviation rate in (0, 0.20].");
        }
        if (conformity == Conformity.MAJOR_DEVIATION && deviationRate <= MINOR_DEVIATION_MAX_RATE) {
            throw new IllegalArgumentException("A MAJOR_DEVIATION evaluation must have a deviation rate strictly greater than 0.20.");
        }
    }

    /**
     * Evaluates a Measure against a Threshold using the metric's Comparison rule.
     * Deviation rate is 0 when conform, otherwise |measure - threshold| / threshold.
     */
    public static Evaluation of(Measure measure, Threshold threshold, Comparison comparison) {
        if (measure == null) {
            throw new IllegalArgumentException("Evaluation measure must not be null.");
        }
        if (threshold == null) {
            throw new IllegalArgumentException("Evaluation threshold must not be null.");
        }
        if (comparison == null) {
            throw new IllegalArgumentException("Evaluation comparison must not be null.");
        }

        if (comparison.isConform(measure, threshold)) {
            return new Evaluation(measure, threshold, comparison, 0.0, Conformity.CONFORM);
        }

        double deviationRate = Math.abs(measure.value() - threshold.value()) / threshold.value();
        Conformity conformity = deviationRate <= MINOR_DEVIATION_MAX_RATE
                ? Conformity.MINOR_DEVIATION
                : Conformity.MAJOR_DEVIATION;
        return new Evaluation(measure, threshold, comparison, deviationRate, conformity);
    }
}
