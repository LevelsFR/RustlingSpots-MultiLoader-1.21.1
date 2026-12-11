package net.levelscraft7.rustlingspots.spot;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BiomeRulePolicyTest {
    @Test
    void replaceUsesOnlyConfiguredValuesAndAnEmptyListDeniesAll() {
        assertEquals(List.of("addon:custom"), BiomeRulePolicy.effectiveValues(
                List.of("minecraft:plains"), List.of("addon:custom"), true));
        assertEquals(List.of(), BiomeRulePolicy.effectiveValues(
                List.of("minecraft:plains"), List.of(), true));
    }

    @Test
    void additiveRulesRetainBuiltInsAndOptionalModIds() {
        assertEquals(List.of("minecraft:plains", "futuremod:biome"), BiomeRulePolicy.effectiveValues(
                List.of("minecraft:plains"), List.of("futuremod:biome"), false));
    }

    @Test
    void legacyCustomizedValuesMigrateAsReplacementAndLegacyEmptyStaysUnrestricted() {
        var customized = BiomeRulePolicy.migrateLegacy(List.of("addon:only_biome"), true);
        assertTrue(customized.replace());
        assertFalse(customized.unrestricted());
        assertEquals(List.of("addon:only_biome"), customized.values());

        var empty = BiomeRulePolicy.migrateLegacy(List.of(), false);
        assertFalse(empty.replace());
        assertTrue(empty.unrestricted());
        assertTrue(empty.values().isEmpty());

        var malformedOnly = BiomeRulePolicy.migrateLegacy(List.of(), true);
        assertTrue(malformedOnly.replace());
        assertFalse(malformedOnly.unrestricted());
    }
}
