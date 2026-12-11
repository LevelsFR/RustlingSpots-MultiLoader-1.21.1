package net.levelscraft7.rustlingspots.api;

import net.levelscraft7.rustlingspots.spot.RustlingSpot;
import net.levelscraft7.rustlingspots.spot.RustlingSpotFamily;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RustlingSpotIdentityTest {
    private static final ResourceLocation DEFINITION_ID = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
    private static final ResourceLocation SOURCE_ID = ResourceLocation.fromNamespaceAndPath("exampleaddon", "summer_event");

    @Test
    void originAndDefinitionAccessorsDistinguishAllSpotKinds() {
        RustlingSpot builtIn = createSpot(false, false, null);
        RustlingSpot customNatural = createSpot(true, false, null);
        RustlingSpot external = createSpot(true, true, SOURCE_ID);

        assertEquals(RustlingSpotOrigin.BUILTIN_NATURAL, builtIn.getOrigin());
        assertTrue(builtIn.getDefinitionId().isEmpty());
        assertEquals(RustlingSpotOrigin.CUSTOM_NATURAL, customNatural.getOrigin());
        assertEquals(DEFINITION_ID, customNatural.getDefinitionId().orElseThrow());
        assertEquals(RustlingSpotOrigin.EXTERNAL, external.getOrigin());
        assertEquals(DEFINITION_ID, external.getDefinitionId().orElseThrow());
        assertEquals(SOURCE_ID, external.getSourceId().orElseThrow());
    }

    @Test
    void existingInteractionEventCarriesIdentityWithoutChangingItsComponents() {
        RustlingSpot spot = createSpot(true, true, SOURCE_ID);
        RustlingSpotInteractionEvent event = new RustlingSpotInteractionEvent(
                null, null, spot, spot.getPosition(), Level.OVERWORLD, Level.OVERWORLD.location(),
                spot.getFamily(), spot.getSpotId(), spot.isCustom(), null);

        assertEquals(RustlingSpotOrigin.EXTERNAL, event.origin());
        assertEquals(DEFINITION_ID, event.definitionId().orElseThrow());
        assertEquals(SOURCE_ID, event.sourceId().orElseThrow());
    }

    private static RustlingSpot createSpot(boolean custom, boolean external, ResourceLocation sourceId) {
        return new RustlingSpot(UUID.randomUUID(), Level.OVERWORLD, new BlockPos(0, 64, 0),
                RustlingSpotFamily.GRASS, "grass", "grass", custom ? DEFINITION_ID : RustlingSpotFamily.GRASS.spotId(),
                null, List.of(), 0L, 0, false, custom, null, 0, sourceId,
                external, 0.0D, true, null);
    }
}
