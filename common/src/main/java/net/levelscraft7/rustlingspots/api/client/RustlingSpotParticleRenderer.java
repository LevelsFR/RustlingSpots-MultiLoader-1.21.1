package net.levelscraft7.rustlingspots.api.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;

/** Client-only renderer that replaces the standard particle burst for one custom definition. */
@FunctionalInterface
public interface RustlingSpotParticleRenderer {
    /** Returns true when the custom burst was rendered and the standard burst should be skipped. */
    boolean render(RustlingSpotClientView spot, ClientLevel level, RandomSource random);
}
