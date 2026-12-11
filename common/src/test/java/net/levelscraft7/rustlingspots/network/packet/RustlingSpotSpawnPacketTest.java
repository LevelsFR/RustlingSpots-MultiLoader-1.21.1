package net.levelscraft7.rustlingspots.network.packet;

import io.netty.buffer.Unpooled;
import net.levelscraft7.rustlingspots.api.RustlingSpotOrigin;
import net.levelscraft7.rustlingspots.spot.RustlingSpotFamily;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RustlingSpotSpawnPacketTest {
    @Test
    void clientSyncCodecPreservesCustomIdentitySourceAndShadowSetting() {
        ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
        ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "summer_event");
        RustlingSpotSpawnPacket packet = new RustlingSpotSpawnPacket(UUID.randomUUID(), new BlockPos(12, 72, -4),
                RustlingSpotFamily.LEAVES, 2, true, List.of(), null, definitionId,
                RustlingSpotOrigin.EXTERNAL, sourceId, false);
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            RustlingSpotSpawnPacket.encode(buffer, packet);
            RustlingSpotSpawnPacket decoded = RustlingSpotSpawnPacket.decode(buffer);

            assertEquals(packet.id(), decoded.id());
            assertEquals(packet.pos(), decoded.pos());
            assertEquals(definitionId, decoded.definitionId());
            assertEquals(sourceId, decoded.sourceId());
            assertEquals(RustlingSpotOrigin.EXTERNAL, decoded.origin());
            assertFalse(decoded.renderShadow());
        } finally {
            buffer.release();
        }
    }
}
