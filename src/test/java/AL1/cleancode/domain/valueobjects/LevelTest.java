package AL1.cleancode.domain.valueobjects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Level")
class LevelTest {

    @Nested
    @DisplayName("Definition & delays")
    class Definition {

        @Test
        void shouldExposeFibonacciDelaysForActiveLevels() {
            assertEquals(OptionalInt.of(1), Level.LEVEL_1.delayInDays());
            assertEquals(OptionalInt.of(2), Level.LEVEL_2.delayInDays());
            assertEquals(OptionalInt.of(3), Level.LEVEL_3.delayInDays());
            assertEquals(OptionalInt.of(5), Level.LEVEL_4.delayInDays());
            assertEquals(OptionalInt.of(8), Level.LEVEL_5.delayInDays());
            assertEquals(OptionalInt.of(13), Level.LEVEL_6.delayInDays());
        }

        @Test
        void shouldHaveNoDelayWhenStabilized() {
            assertEquals(OptionalInt.empty(), Level.STABILIZED.delayInDays());
            assertTrue(Level.STABILIZED.isStabilized());
            assertFalse(Level.LEVEL_1.isStabilized());
        }
    }

    @Nested
    @DisplayName("Transitions")
    class Transitions {

        @Test
        void shouldAdvanceOnConformAndStabilizeAfterLevel6() {
            assertEquals(Level.LEVEL_2, Level.LEVEL_1.nextLevelFor(Conformity.CONFORM));
            assertEquals(Level.LEVEL_6, Level.LEVEL_5.nextLevelFor(Conformity.CONFORM));
            assertEquals(Level.STABILIZED, Level.LEVEL_6.nextLevelFor(Conformity.CONFORM));
        }

        @Test
        void shouldRegressByOneOnMinorDeviationWithMinimumLevel1() {
            assertEquals(Level.LEVEL_1, Level.LEVEL_1.nextLevelFor(Conformity.MINOR_DEVIATION));
            assertEquals(Level.LEVEL_2, Level.LEVEL_3.nextLevelFor(Conformity.MINOR_DEVIATION));
        }

        @Test
        void shouldResetToLevel1OnMajorDeviation() {
            assertEquals(Level.LEVEL_1, Level.LEVEL_5.nextLevelFor(Conformity.MAJOR_DEVIATION));
        }

        @Test
        void shouldRejectTransitionFromStabilizedOrNullConformity() {
            assertThrows(IllegalStateException.class, () -> Level.STABILIZED.nextLevelFor(Conformity.CONFORM));
            assertThrows(IllegalArgumentException.class, () -> Level.LEVEL_1.nextLevelFor(null));
        }
    }
}
