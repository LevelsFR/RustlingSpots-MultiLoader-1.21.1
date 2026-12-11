package net.levelscraft7.rustlingspots.api;

import net.levelscraft7.rustlingspots.api.client.RustlingSpotClientApi;
import net.levelscraft7.rustlingspots.api.client.RustlingSpotParticleRenderer;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RustlingSpotClientApiTest {
    @Test
    void customParticleRendererRegistrationIsScopedAndReplaceProtected() {
        ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
        RustlingSpotParticleRenderer renderer = (spot, level, random) -> true;

        assertTrue(RustlingSpotClientApi.registerParticleRenderer(definitionId, renderer));
        assertFalse(RustlingSpotClientApi.registerParticleRenderer(definitionId, (spot, level, random) -> true));
        assertTrue(RustlingSpotClientApi.unregisterParticleRenderer(definitionId));
        assertFalse(RustlingSpotClientApi.unregisterParticleRenderer(definitionId));
    }
}
