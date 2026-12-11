package net.levelscraft7.rustlingspots.config;

import net.levelscraft7.rustlingspots.spot.RustlingSpotFamily;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RustlingServerConfigSnapshotTest {
    @Test
    void nullBlacklistEntriesAreReportedByValidation() {
        var error = validSnapshot(Collections.singletonList(null)).validationError();

        assertTrue(error.isPresent());
        assertTrue(error.get().contains("dimension blacklist"));
    }

    private static RustlingServerConfigSnapshot validSnapshot(List<String> blacklistedDimensions) {
        var rates = new EnumMap<RustlingSpotFamily, Double>(RustlingSpotFamily.class);
        for (RustlingSpotFamily family : RustlingSpotFamily.values()) {
            rates.put(family, 1.0D);
        }
        return new RustlingServerConfigSnapshot(true, false, 16, 6000, 2.0D, 3.0D,
                200, 0.1D, 8, 64, true, blacklistedDimensions, 0.0025D,
                true, true, 0.02D, false, 1, 2, false, 0.01D,
                true, 0.35D, 0.01D, 5, 75, true, 0.4D, 0.4D, rates);
    }
}
