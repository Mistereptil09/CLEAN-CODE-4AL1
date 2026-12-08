package AL1.cleancode.domain.valueobjects;

/**
 * Target value to satisfy for a given metric.
 * Domain condition: a threshold must always be strictly positive (> 0).
 */
public record Threshold(double value) {
    public Threshold {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Threshold must be a finite number strictly greater than 0.");
        }
    }
}
