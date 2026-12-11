package net.levelscraft7.rustlingspots.spot;

import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import net.levelscraft7.rustlingspots.api.RustlingSpotOrigin;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomSpotRenderShadowTest {
    @Test
    void renderShadowDefaultsToExistingBehaviorAndAcceptsFalse() {
        assertTrue(CustomSpotDefinitionRegistry.parseRenderShadow(JsonParser.parseString("{}").getAsJsonObject()));
        assertTrue(CustomSpotDefinitionRegistry.parseRenderShadow(
                JsonParser.parseString("{\"render_shadow\":true}").getAsJsonObject()));
        assertFalse(CustomSpotDefinitionRegistry.parseRenderShadow(
                JsonParser.parseString("{\"render_shadow\":false}").getAsJsonObject()));
        assertThrows(JsonParseException.class, () -> CustomSpotDefinitionRegistry.parseRenderShadow(
                JsonParser.parseString("{\"render_shadow\":\"false\"}").getAsJsonObject()));
    }

    @Test
    void definitionMetadataIsCopiedToCreatedSpotAndSpawnPacket() {
        ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
        ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "summer_event");
        SpotSpawnTemplate template = new SpotSpawnTemplate(definitionId, RustlingSpotFamily.LEAVES,
                "grass", "grass", "Festival", 0, 1, List.of(), true, null, false);
        CustomSpotDefinition definition = new CustomSpotDefinition(template, Set.of(Level.OVERWORLD),
                List.of(), List.of(), SpotSpawnMode.EXTERNAL_ONLY);
        RustlingSpot spot = template.createSpot(UUID.randomUUID(), Level.OVERWORLD, new BlockPos(2, 64, 3),
                40L, 0, false, null, 1200, sourceId, true, 6.0D, false, null, definition.template().renderShadow());
        var packet = new net.levelscraft7.rustlingspots.network.packet.RustlingSpotSpawnPacket(spot);

        assertEquals(SpotSpawnMode.EXTERNAL_ONLY, definition.spawnMode());
        assertEquals(RustlingSpotOrigin.EXTERNAL, packet.origin());
        assertEquals(definitionId, packet.definitionId());
        assertEquals(sourceId, packet.sourceId());
        assertFalse(packet.renderShadow());
    }

    @Test
    void spawnModeStillDefaultsToNaturalAndAcceptsExternalOnly() {
        assertEquals(SpotSpawnMode.NATURAL, SpotSpawnMode.fromSerializedName(null));
        assertEquals(SpotSpawnMode.NATURAL, SpotSpawnMode.fromSerializedName("natural"));
        assertEquals(SpotSpawnMode.EXTERNAL_ONLY, SpotSpawnMode.fromSerializedName("external_only"));
    }
}
