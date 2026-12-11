package net.levelscraft7.rustlingspots.api.client;

import net.levelscraft7.rustlingspots.api.RustlingSpotOrigin;
import net.levelscraft7.rustlingspots.spot.RustlingSpotFamily;
import net.levelscraft7.rustlingspots.spot.WeightedParticleReference;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Immutable client-only view of the metadata synchronized for one active spot. */
public record RustlingSpotClientView(
        UUID id,
        BlockPos position,
        RustlingSpotFamily family,
        int ambientVariant,
        boolean shiny,
        List<WeightedParticleReference> particles,
        Optional<ResourceLocation> ambientSoundId,
        Optional<ResourceLocation> definitionId,
        RustlingSpotOrigin origin,
        Optional<ResourceLocation> sourceId,
        boolean renderShadow
) {
    public RustlingSpotClientView {
        Objects.requireNonNull(id, "id");
        position = Objects.requireNonNull(position, "position").immutable();
        Objects.requireNonNull(family, "family");
        particles = particles == null ? List.of() : List.copyOf(particles);
        ambientSoundId = ambientSoundId == null ? Optional.empty() : ambientSoundId;
        definitionId = definitionId == null ? Optional.empty() : definitionId;
        Objects.requireNonNull(origin, "origin");
        sourceId = sourceId == null ? Optional.empty() : sourceId;
    }
}
