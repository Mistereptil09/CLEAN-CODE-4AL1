package AL1.cleancode.domain.valueobjects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Evaluation")
class EvaluationTest {

    @Nested
    @DisplayName("Object creation")
    class Creation {

        @Test
        void shouldCreateConsistentEvaluation() {
            Evaluation evaluation = new Evaluation(
                    new Measure(12.0),
                    new Threshold(10.0),
                    Comparison.AT_MOST,
                    0.20,
                    Conformity.MINOR_DEVIATION
            );
            assertEquals(Conformity.MINOR_DEVIATION, evaluation.conformity());
            assertEquals(0.20, evaluation.deviationRate(), 1e-9);
        }

        @Test
        void shouldRejectInconsistentConformityAndDeviationRate() {
            Measure measure = new Measure(12.0);
            Threshold threshold = new Threshold(10.0);

            assertThrows(IllegalArgumentException.class, () ->
                    new Evaluation(measure, threshold, Comparison.AT_MOST, 0.10, Conformity.CONFORM));
            assertThrows(IllegalArgumentException.class, () ->
                    new Evaluation(measure, threshold, Comparison.AT_MOST, 0.0, Conformity.MINOR_DEVIATION));
            assertThrows(IllegalArgumentException.class, () ->
                    new Evaluation(measure, threshold, Comparison.AT_MOST, 0.25, Conformity.MINOR_DEVIATION));
            assertThrows(IllegalArgumentException.class, () ->
                    new Evaluation(measure, threshold, Comparison.AT_MOST, 0.20, Conformity.MAJOR_DEVIATION));
        }
    }

    @Nested
    @DisplayName("Evaluation computation")
    class Computation {

        @Test
        void shouldBeConformWhenSatisfyingAtMostAndAtLeast() {
            Evaluation atMost = Evaluation.of(new Measure(10.0), new Threshold(10.0), Comparison.AT_MOST);
            assertEquals(Conformity.CONFORM, atMost.conformity());
            assertEquals(0.0, atMost.deviationRate(), 1e-9);

            Evaluation atLeast = Evaluation.of(new Measure(85.0), new Threshold(80.0), Comparison.AT_LEAST);
            assertEquals(Conformity.CONFORM, atLeast.conformity());
            assertEquals(0.0, atLeast.deviationRate(), 1e-9);
        }

        @Test
        void shouldClassifyUpTo20PercentAsMinorDeviation() {
            Evaluation evaluation = Evaluation.of(new Measure(12.0), new Threshold(10.0), Comparison.AT_MOST);
            assertEquals(Conformity.MINOR_DEVIATION, evaluation.conformity());
            assertEquals(0.20, evaluation.deviationRate(), 1e-9);
        }

        @Test
        void shouldClassifyAbove20PercentAsMajorDeviation() {
            Evaluation evaluation = Evaluation.of(new Measure(13.0), new Threshold(10.0), Comparison.AT_MOST);
            assertEquals(Conformity.MAJOR_DEVIATION, evaluation.conformity());
            assertEquals(0.30, evaluation.deviationRate(), 1e-9);
        }
    }
}
