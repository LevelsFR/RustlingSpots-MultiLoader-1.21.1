package net.levelscraft7.rustlingspots.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RustlingSpotRewardWeightTest {
    @Test
    void sequentialModifierResultsAreBoundedWithoutIntegerOverflow() {
        int weight = Integer.MAX_VALUE;
        weight = RustlingSpotAddonApi.clampRewardWeight(weight);
        assertEquals(1_000_000, weight);
        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> current * 2);
        assertEquals(1_000_000, weight);
        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> current / 2);
        assertEquals(500_000, weight);
        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> Integer.MIN_VALUE);
        assertEquals(0, weight);
    }

    @Test
    void modifiersReceivePriorResultsAndCanAdjustZeroWeights() {
        int weight = RustlingSpotAddonApi.applyRewardWeight(20, current -> current * 2);
        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> current + 5);
        assertEquals(45, weight);

        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> 0);
        assertEquals(0, weight);
        boolean[] laterModifierCalled = {false};
        weight = RustlingSpotAddonApi.applyRewardWeight(weight, current -> {
            laterModifierCalled[0] = true;
            return current + 3;
        });
        assertEquals(0, weight);
        assertFalse(laterModifierCalled[0]);
    }
}
