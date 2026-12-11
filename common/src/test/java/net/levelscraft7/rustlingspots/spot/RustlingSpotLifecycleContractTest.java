package net.levelscraft7.rustlingspots.spot;

import net.levelscraft7.rustlingspots.api.RustlingSpotLifecycleEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RustlingSpotLifecycleContractTest {
    @Test
    void expirationEmitsExpiredThenRemovedExactlyOnce() {
        assertEquals(List.of(
                        RustlingSpotLifecycleEvent.Type.EXPIRED,
                        RustlingSpotLifecycleEvent.Type.REMOVED),
                RustlingSpotLifecycleService.removalEvents(RustlingSpotLifecycleEvent.RemovalReason.EXPIRED));
    }

    @Test
    void otherRemovalReasonsEmitOnlyRemoved() {
        for (RustlingSpotLifecycleEvent.RemovalReason reason : RustlingSpotLifecycleEvent.RemovalReason.values()) {
            if (reason != RustlingSpotLifecycleEvent.RemovalReason.EXPIRED) {
                assertEquals(List.of(RustlingSpotLifecycleEvent.Type.REMOVED),
                        RustlingSpotLifecycleService.removalEvents(reason), reason.name());
            }
        }
    }
}
