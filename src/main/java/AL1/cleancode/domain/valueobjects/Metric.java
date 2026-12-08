package AL1.cleancode.domain.valueobjects;

/**
 * Quality metric definition (code, human-readable label, unit, and comparison direction).
 * Domain note:
 * - {@code code} is kept as a String (rather than a closed enum) so new metrics can be
 *   added easily without modifying this class.
 * - {@code unit} may be "—" for dimensionless metrics (e.g. cyclomatic complexity, parameter count).
 */
public record Metric(
        String code,
        String label,
        String unit,
        Comparison comparison
) {
    public Metric {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Metric code must not be null or blank.");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Metric label must not be null or blank.");
        }
        if (unit == null  || unit.isBlank()) {
            throw new IllegalArgumentException("Metric unit must not be null.");
        }
        if (comparison == null) {
            throw new IllegalArgumentException("Metric comparison must not be null.");
        }
    }
}
