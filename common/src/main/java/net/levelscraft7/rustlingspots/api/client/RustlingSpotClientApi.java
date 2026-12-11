package net.levelscraft7.rustlingspots.api.client;

import net.levelscraft7.rustlingspots.api.RustlingSpotOrigin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Client-only extension points for custom Rustling Spot definitions. */
public final class RustlingSpotClientApi {
    private static final Logger LOGGER = LoggerFactory.getLogger(RustlingSpotClientApi.class);
    private static final Map<ResourceLocation, RustlingSpotParticleRenderer> PARTICLE_RENDERERS = new ConcurrentHashMap<>();

    private RustlingSpotClientApi() {
    }

    /** Registers one renderer for a custom definition id. Registration must run from client initialization. */
    public static boolean registerParticleRenderer(ResourceLocation definitionId, RustlingSpotParticleRenderer renderer) {
        Objects.requireNonNull(definitionId, "definitionId");
        Objects.requireNonNull(renderer, "renderer");
        return PARTICLE_RENDERERS.putIfAbsent(definitionId, renderer) == null;
    }

    /** Removes the renderer registered for this custom definition id. */
    public static boolean unregisterParticleRenderer(ResourceLocation definitionId) {
        return definitionId != null && PARTICLE_RENDERERS.remove(definitionId) != null;
    }

    /**
     * Called by the built-in client renderer. Returns true when an addon renderer handled this spot's burst.
     * Listener failures are logged and fall back to the standard Rustling Spots particles.
     */
    public static boolean renderCustomParticles(RustlingSpotClientView spot) {
        if (spot == null || spot.origin() == RustlingSpotOrigin.BUILTIN_NATURAL
                || spot.definitionId().isEmpty()) {
            return false;
        }
        RustlingSpotParticleRenderer renderer = PARTICLE_RENDERERS.get(spot.definitionId().get());
        ClientLevel level = Minecraft.getInstance().level;
        if (renderer == null || level == null) {
            return false;
        }
        try {
            return renderer.render(spot, level, level.random);
        } catch (RuntimeException exception) {
            LOGGER.error("Custom Rustling Spot particle renderer failed for definition {} (spotId={})",
                    spot.definitionId().get(), spot.id(), exception);
            return false;
        }
    }
}
