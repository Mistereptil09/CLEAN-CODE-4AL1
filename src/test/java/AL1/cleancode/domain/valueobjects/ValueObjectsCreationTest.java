package AL1.cleancode.domain.valueobjects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Value Objects - Creation")
class ValueObjectsCreationTest {

    @Nested
    @DisplayName("Threshold creation")
    class ThresholdCreation {

        @Test
        void shouldCreatePositiveThreshold() {
            Threshold threshold = new Threshold(10.0);
            assertEquals(10.0, threshold.value());
        }

        @Test
        void shouldRejectZeroNegativeOrNonFiniteThreshold() {
            assertThrows(IllegalArgumentException.class, () -> new Threshold(0.0));
            assertThrows(IllegalArgumentException.class, () -> new Threshold(-5.0));
            assertThrows(IllegalArgumentException.class, () -> new Threshold(Double.NaN));
            assertThrows(IllegalArgumentException.class, () -> new Threshold(Double.POSITIVE_INFINITY));
        }
    }

    @Nested
    @DisplayName("Measure creation")
    class MeasureCreation {

        @Test
        void shouldCreateZeroOrPositiveMeasure() {
            assertEquals(0.0, new Measure(0.0).value());
            assertEquals(12.5, new Measure(12.5).value());
        }

        @Test
        void shouldRejectNegativeOrNonFiniteMeasure() {
            assertThrows(IllegalArgumentException.class, () -> new Measure(-0.1));
            assertThrows(IllegalArgumentException.class, () -> new Measure(Double.NaN));
            assertThrows(IllegalArgumentException.class, () -> new Measure(Double.NEGATIVE_INFINITY));
        }
    }

    @Nested
    @DisplayName("Metric creation")
    class MetricCreation {

        @Test
        void shouldCreateValidMetric() {
            Metric metric = new Metric("TEST_COVERAGE", "Couverture de test", "%", Comparison.AT_LEAST);
            assertEquals("TEST_COVERAGE", metric.code());
            assertEquals("Couverture de test", metric.label());
            assertEquals("%", metric.unit());
            assertEquals(Comparison.AT_LEAST, metric.comparison());
        }

        @Test
        void shouldAllowEmptyUnitForDimensionlessMetrics() {
            Metric metric = new Metric("CYCLOMATIC_COMPLEXITY", "Complexité cyclomatique", "", Comparison.AT_MOST);
            assertEquals("", metric.unit());
        }

        @Test
        void shouldRejectInvalidMetricFields() {
            assertThrows(IllegalArgumentException.class, () -> new Metric(null, "Label", "%", Comparison.AT_LEAST));
            assertThrows(IllegalArgumentException.class, () -> new Metric("   ", "Label", "%", Comparison.AT_LEAST));
            assertThrows(IllegalArgumentException.class, () -> new Metric("CODE", "", "%", Comparison.AT_LEAST));
            assertThrows(IllegalArgumentException.class, () -> new Metric("CODE", "Label", null, Comparison.AT_LEAST));
            assertThrows(IllegalArgumentException.class, () -> new Metric("CODE", "Label", "%", null));
        }
    }

    @Nested
    @DisplayName("UserId creation")
    class UserIdCreation {

        @Test
        void shouldCreateValidUserId() {
            UserId userId = new UserId("dev-1");
            assertEquals("dev-1", userId.value());
        }

        @Test
        void shouldRejectNullOrBlankUserId() {
            assertThrows(IllegalArgumentException.class, () -> new UserId(null));
            assertThrows(IllegalArgumentException.class, () -> new UserId("   "));
        }
    }
}
