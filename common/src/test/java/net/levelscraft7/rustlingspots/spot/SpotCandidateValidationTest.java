package net.levelscraft7.rustlingspots.spot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpotCandidateValidationTest {
    @Test
    void flyingRequiresSupportStateThatIsNotAir() {
        assertFalse(SpotCandidateValidation.isFlyingSupport(true));
        assertTrue(SpotCandidateValidation.isFlyingSupport(false));
    }

    @Test
    void candidateAndSupportMustBothFitTheActiveDimensionsBuildRange() {
        assertTrue(SpotCandidateValidation.isWithinBuildHeight(-64, 320, 310, 311));
        assertTrue(SpotCandidateValidation.isWithinBuildHeight(0, 256, 20, 21));
        assertFalse(SpotCandidateValidation.isWithinBuildHeight(0, 256, 255, 256));
        assertFalse(SpotCandidateValidation.isWithinBuildHeight(-64, 320, -65, -64));
        assertFalse(SpotCandidateValidation.isWithinBuildHeight(-64, 320, 319, 320));
    }
}
