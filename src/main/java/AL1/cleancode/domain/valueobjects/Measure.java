package AL1.cleancode.domain.valueobjects;

/**
 * Metric value recorded during a code review.
 * Domain condition: a measured value must be greater than or equal to 0.
 */
public record Measure(double value) {
    public Measure {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Measure must be a finite number greater than or equal to 0.");
        }
    }
}
