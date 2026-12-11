package net.levelscraft7.rustlingspots.spot;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RustlingDimensionPolicyTest {
    @Test
    void emptyBlacklistAllowsEveryDimension() {
        var rules = RustlingDimensionPolicy.compileRules(List.of());

        assertFalse(rules.matches(ResourceLocation.fromNamespaceAndPath("minecraft", "overworld")));
        assertFalse(rules.matches(ResourceLocation.fromNamespaceAndPath("cobblesafari", "dungeon_paris")));
    }

    @Test
    void exactAndNamespaceRulesMatchOnlyTheirDimensionIds() {
        var exact = RustlingDimensionPolicy.compileRules(List.of("cobblesafari:dungeon_paris"));
        var wildcard = RustlingDimensionPolicy.compileRules(List.of("cobblesafari:*") );
        var uninstalled = RustlingDimensionPolicy.compileRules(List.of("futuremod:dimension"));

        assertTrue(exact.matches(ResourceLocation.fromNamespaceAndPath("cobblesafari", "dungeon_paris")));
        assertFalse(exact.matches(ResourceLocation.fromNamespaceAndPath("cobblesafari", "unionroom")));
        assertTrue(wildcard.matches(ResourceLocation.fromNamespaceAndPath("cobblesafari", "unionroom")));
        assertFalse(wildcard.matches(ResourceLocation.fromNamespaceAndPath("minecraft", "overworld")));
        assertTrue(uninstalled.matches(ResourceLocation.fromNamespaceAndPath("futuremod", "dimension")));
    }

    @Test
    void malformedPatternsAreRejectedWithoutDiscardingValidPatterns() {
        assertTrue(RustlingDimensionPolicy.validate("cobblesafari:*").isEmpty());
        assertTrue(RustlingDimensionPolicy.validate("cobblesafari:dungeon_paris").isEmpty());
        assertTrue(RustlingDimensionPolicy.validate("CobbleSafari:*").isPresent());
        assertTrue(RustlingDimensionPolicy.validate("cobblesafari:bad id").isPresent());

        var rules = RustlingDimensionPolicy.compileRules(List.of("invalid namespace:*", "cobblesafari:*"));
        assertTrue(rules.matches(ResourceLocation.fromNamespaceAndPath("cobblesafari", "dungeon_paris")));
    }
}
