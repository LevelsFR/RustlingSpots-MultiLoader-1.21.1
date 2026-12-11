package net.levelscraft7.rustlingspots.spot;

import net.levelscraft7.rustlingspots.common.RustlingSpotsCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;


import java.util.Locale;
import java.util.Optional;

/**
 * Families describe the environment theme for rustling spots.
 */
public enum RustlingSpotFamily {
    GRASS,
    SAND,
    WATER,
    SNOW,
    LEAVES,
    CAVE,
    NETHERFLAMME,
    SOULFLAME,
    FLYING,
    UNDERWATER,
    END,
    GEODE;

    public String serializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ResourceLocation spotId() {
        return ResourceLocation.fromNamespaceAndPath(RustlingSpotsCommon.MOD_ID, serializedName());
    }

    public static Optional<RustlingSpotFamily> fromSerializedName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }

        for (RustlingSpotFamily family : values()) {
            if (family.serializedName().equalsIgnoreCase(name.trim())) {
                return Optional.of(family);
            }
        }
        return Optional.empty();
    }

    /**
     * Determines the family based on the surface block beneath the chosen position.
     */
    public static Optional<RustlingSpotFamily> fromSurfaceBlock(BlockState state, Level level, BlockPos pos) {
        return RustlingSpotFamilyConfigService.resolve(state, level, pos);
    }
}
