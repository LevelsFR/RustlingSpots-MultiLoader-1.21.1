package net.levelscraft7.rustlingspots.spot;

import net.minecraft.world.level.block.state.BlockState;

/** Small shared geometry checks used by production searches and spawn diagnostics. */
final class SpotCandidateValidation {
    private SpotCandidateValidation() {
    }

    static boolean isFlyingSupport(BlockState state) {
        return state != null && isFlyingSupport(state.isAir());
    }

    static boolean isFlyingSupport(boolean isAir) {
        return !isAir;
    }

    static boolean isWithinBuildHeight(int minBuildHeight, int maxBuildHeight, int supportY, int candidateY) {
        return supportY >= minBuildHeight && supportY < maxBuildHeight
                && candidateY >= minBuildHeight && candidateY < maxBuildHeight;
    }
}
