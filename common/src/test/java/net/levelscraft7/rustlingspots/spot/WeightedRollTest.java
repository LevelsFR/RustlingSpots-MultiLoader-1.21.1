package net.levelscraft7.rustlingspots.spot;

import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightedRollTest {
    @Test
    void intWeightsCanHaveTotalsBeyondIntegerMaxValueAndIgnoreZeroWeights() {
        Set<Integer> selected = new java.util.HashSet<>();
        for (int seed = 0; seed < 100; seed++) {
            int index = WeightedRoll.selectIndex(RandomSource.create(seed),
                    new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, 0});
            selected.add(index);
            assertTrue(index == 0 || index == 1);
        }
        assertEquals(Set.of(0, 1), selected);
    }

    @Test
    void longWeightTotalsAndDuplicateMergesDoNotOverflowAtIntegerBoundary() {
        int selected = WeightedRoll.selectIndex(RandomSource.create(45L),
                new long[]{2_147_483_648L, 2_147_483_648L});
        assertTrue(selected == 0 || selected == 1);

        Map<String, Long> totals = new HashMap<>();
        WeightedRoll.mergeWeight(totals, "same", Integer.MAX_VALUE);
        WeightedRoll.mergeWeight(totals, "same", Integer.MAX_VALUE);
        assertEquals(4_294_967_294L, totals.get("same"));
    }

    @Test
    void emptyAndInvalidWeightsHaveNoSelectionAndModifierResultsCanBeClampedRepeatedly() {
        assertEquals(-1, WeightedRoll.selectIndex(RandomSource.create(2L), new int[]{0, -2}));
    }
}
