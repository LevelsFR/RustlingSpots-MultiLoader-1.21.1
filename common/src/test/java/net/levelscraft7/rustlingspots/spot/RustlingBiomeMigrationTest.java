package net.levelscraft7.rustlingspots.spot;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RustlingBiomeMigrationTest {
    @TempDir
    Path directory;

    @Test
    void migratesLegacyFileAndKeepsOriginalBackup() throws IOException {
        Path config = directory.resolve("grass.json");
        String original = "{\"replace\":false,\"values\":[\"minecraft:plains\"]}";
        Files.writeString(config, original);

        var result = RustlingSpotFamilyConfigService.readBiomeConfig(RustlingSpotFamily.GRASS, config);

        assertTrue(result.valid());
        assertTrue(result.replace());
        assertFalse(result.unrestricted());
        assertEquals(List.of("minecraft:plains"), result.values());
        assertEquals(original, Files.readString(directory.resolve("grass.json.v1.bak")));
        var migrated = JsonParser.parseString(Files.readString(config)).getAsJsonObject();
        assertEquals(2, migrated.get("format_version").getAsInt());
        assertTrue(migrated.get("replace").getAsBoolean());
        assertFalse(Files.exists(directory.resolve("grass.json.v2.tmp")));

        RustlingSpotFamilyConfigService.readBiomeConfig(RustlingSpotFamily.GRASS, config);
        assertFalse(Files.exists(directory.resolve("grass.json.v1.2.bak")));
    }

    @Test
    void emptyLegacyListRemainsUnrestricted() throws IOException {
        Path config = directory.resolve("grass.json");
        Files.writeString(config, "{\"values\":[]}");

        var result = RustlingSpotFamilyConfigService.readBiomeConfig(RustlingSpotFamily.GRASS, config);

        assertTrue(result.valid());
        assertFalse(result.replace());
        assertTrue(result.unrestricted());
        assertTrue(result.values().isEmpty());
        assertTrue(Files.exists(directory.resolve("grass.json.v1.bak")));
    }
}
