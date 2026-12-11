package net.levelscraft7.rustlingspots.spot;

import net.levelscraft7.rustlingspots.api.RustlingSpotAddonApi;
import net.levelscraft7.rustlingspots.api.RustlingSpotLifecycleEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/** Keeps spot registration, client synchronization and addon notifications in one path. */
public final class RustlingSpotLifecycleService {
    private static final List<RustlingSpotLifecycleEvent.Type> EXPIRATION_EVENTS =
            List.of(RustlingSpotLifecycleEvent.Type.EXPIRED, RustlingSpotLifecycleEvent.Type.REMOVED);
    private static final List<RustlingSpotLifecycleEvent.Type> REMOVAL_EVENTS =
            List.of(RustlingSpotLifecycleEvent.Type.REMOVED);

    private RustlingSpotLifecycleService() {
    }

    public static boolean add(ServerLevel level, RustlingSpot spot) {
        if (level == null || spot == null || !level.getServer().isSameThread()
                || !level.dimension().equals(spot.getDimension())
                || !RustlingDimensionPolicy.allows(level)) {
            return false;
        }
        if (!RustlingSpotService.MANAGER.addIfAbsent(spot)) {
            return false;
        }
        RustlingSpotSyncService.broadcastSpawn(level, spot);
        RustlingSpotAddonApi.fireLifecycleEvent(new RustlingSpotLifecycleEvent(
                RustlingSpotLifecycleEvent.Type.CREATED, level, spot, Optional.empty(), null));
        return true;
    }

    public static boolean remove(ServerLevel level, RustlingSpot spot, RustlingSpotLifecycleEvent.RemovalReason reason,
                                 ServerPlayer player) {
        if (level == null || spot == null || reason == null || !level.getServer().isSameThread()
                || !level.dimension().equals(spot.getDimension()) || (player != null && player.serverLevel() != level)) {
            return false;
        }
        if (!RustlingSpotService.MANAGER.removeIfPresent(spot)) {
            return false;
        }
        RustlingSpotSyncService.broadcastRemove(level, spot);
        Optional<ServerPlayer> optionalPlayer = Optional.ofNullable(player);
        for (RustlingSpotLifecycleEvent.Type type : removalEvents(reason)) {
            RustlingSpotAddonApi.fireLifecycleEvent(new RustlingSpotLifecycleEvent(
                    type, level, spot, optionalPlayer, reason));
        }
        return true;
    }

    static List<RustlingSpotLifecycleEvent.Type> removalEvents(RustlingSpotLifecycleEvent.RemovalReason reason) {
        return reason == RustlingSpotLifecycleEvent.RemovalReason.EXPIRED
                ? EXPIRATION_EVENTS : REMOVAL_EVENTS;
    }
}
