package net.levelscraft7.rustlingspots.spot;

import java.util.ArrayList;
import java.util.List;

/** Compatibility rules for versioned per-family biome allowlists. */
final class BiomeRulePolicy {
    private BiomeRulePolicy() {
    }

    static Migration migrateLegacy(List<String> values, boolean hadEntries) {
        List<String> preserved = List.copyOf(values);
        if (!preserved.isEmpty()) {
            return new Migration(true, false, preserved);
        }
        return hadEntries
                ? new Migration(true, false, preserved)
                : new Migration(false, true, preserved);
    }

    static List<String> effectiveValues(List<String> builtIns, List<String> configured, boolean replace) {
        if (replace) {
            return List.copyOf(configured);
        }
        List<String> values = new ArrayList<>(builtIns);
        values.addAll(configured);
        return List.copyOf(values);
    }

    record Migration(boolean replace, boolean unrestricted, List<String> values) {
    }
}
