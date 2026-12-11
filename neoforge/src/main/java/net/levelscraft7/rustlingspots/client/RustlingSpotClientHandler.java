package net.levelscraft7.rustlingspots.client;

import net.levelscraft7.rustlingspots.network.packet.RustlingSpotSpawnPacket;
import net.levelscraft7.rustlingspots.network.packet.RustlingSpotSyncPacket;
import net.levelscraft7.rustlingspots.api.client.RustlingSpotClientApi;
import net.levelscraft7.rustlingspots.api.client.RustlingSpotClientView;
import net.levelscraft7.rustlingspots.spot.RustlingSoundResolver;
import net.levelscraft7.rustlingspots.spot.RustlingSpotFamily;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Maintains client-side rendering state for active rustling spots.
 */
public final class RustlingSpotClientHandler {
    private static final Map<UUID, ClientSpot> ACTIVE = new HashMap<>();
    private static ResourceKey<Level> currentDimension;

    private RustlingSpotClientHandler() {
    }

    public static void bootstrap() {
        NeoForge.EVENT_BUS.register(new RustlingSpotClientHandler());
        NeoForge.EVENT_BUS.register(new RustlingSpotRenderer());
    }

    public static Iterable<ClientSpot> activeSpots() {
        return ACTIVE.values();
    }

    public static void handleSpawn(RustlingSpotSpawnPacket packet) {
        ACTIVE.put(packet.id(), new ClientSpot(packet, true));
    }

    public static void handleSync(RustlingSpotSyncPacket packet) {
        ACTIVE.clear();
        for (RustlingSpotSpawnPacket spot : packet.spots()) {
            ACTIVE.put(spot.id(), new ClientSpot(spot, false));
        }
    }

    public static void handleRemove(UUID id) {
        ACTIVE.remove(id);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ResourceKey<Level> dimension = mc.level != null ? mc.level.dimension() : null;

        if (mc.level == null || !Objects.equals(currentDimension, dimension)) {
            ACTIVE.clear();
            currentDimension = dimension;
            return;
        }

        long time = mc.level.getGameTime();
        ACTIVE.values().forEach(spot -> spot.tick(time, mc.player));
    }

    static final class ClientSpot {
        private final RustlingSpotClientView view;
        private final SoundEvent ambientSound;
        private boolean approachCuePlayed;

        private ClientSpot(RustlingSpotSpawnPacket packet, boolean playApproachCue) {
            this.view = new RustlingSpotClientView(packet.id(), packet.pos(), packet.family(),
                    packet.ambientVariant(), packet.shiny(), packet.particles(),
                    java.util.Optional.ofNullable(packet.ambientSoundId()),
                    java.util.Optional.ofNullable(packet.definitionId()), packet.origin(),
                    java.util.Optional.ofNullable(packet.sourceId()), packet.renderShadow());
            this.ambientSound = view.ambientSoundId().map(soundId ->
                    BuiltInRegistries.SOUND_EVENT.getOptional(soundId).orElse(null)).orElse(null);
            this.approachCuePlayed = !playApproachCue;
        }

        BlockPos getPos() {
            return view.position();
        }

        RustlingSpotFamily getFamily() {
            return view.family();
        }

        boolean isShiny() {
            return view.shiny();
        }

        boolean shouldRenderShadow() {
            return view.renderShadow();
        }

        private void tick(long gameTime, LocalPlayer player) {
            if (gameTime % 10 == 0) {
                if (!RustlingSpotClientApi.renderCustomParticles(view)) {
                    RustlingParticles.spawn(view.family(), view.position(), view.shiny(), view.particles());
                }
            }
            if (!approachCuePlayed && player != null
                    && player.distanceToSqr(view.position().getX() + 0.5D, view.position().getY() + 0.5D,
                    view.position().getZ() + 0.5D) <= 64.0D) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    float pitch = 0.92F + mc.level.random.nextFloat() * 0.16F;
                    mc.level.playLocalSound(view.position().getX() + 0.5D, view.position().getY() + 0.5D,
                            view.position().getZ() + 0.5D,
                            ambientSound != null ? ambientSound : RustlingSoundResolver.ambientVariant(view.ambientVariant()),
                            SoundSource.AMBIENT, 0.22F, pitch, false);
                    approachCuePlayed = true;
                }
            }
        }
    }
}
