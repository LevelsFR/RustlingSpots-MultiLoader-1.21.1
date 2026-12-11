package net.levelscraft7.rustlingspots.spot;

import net.levelscraft7.rustlingspots.config.RustlingSpotsServerConfig;
import net.levelscraft7.rustlingspots.compat.CobblemonRaidDensCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** Compiled, shared dimension eligibility rules for every Rustling Spot entry point. */
public final class RustlingDimensionPolicy {
    private static final Logger LOGGER = LoggerFactory.getLogger(RustlingDimensionPolicy.class);
    private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
    private static volatile CompiledRules rules = new CompiledRules(Set.of(), Set.of());

    private RustlingDimensionPolicy() {
    }

    public static void reload() {
        List<String> configured = RustlingSpotsServerConfig.GENERAL.blacklisted_dimensions;
        rules = compileRules(configured);
    }

    static CompiledRules compileRules(List<String> configured) {
        Set<ResourceLocation> exact = new HashSet<>();
        Set<String> namespaces = new HashSet<>();
        if (configured != null) {
            for (String value : configured) {
                String rule = value == null ? "" : value.trim();
                Optional<String> error = validate(rule);
                if (error.isPresent()) {
                    LOGGER.warn("[Rustling Spots] Ignoring invalid blacklisted_dimensions entry '{}': {}", value, error.get());
                    continue;
                }
                if (rule.endsWith(":*")) {
                    namespaces.add(rule.substring(0, rule.length() - 2));
                } else {
                    exact.add(ResourceLocation.tryParse(rule));
                }
            }
        }
        return new CompiledRules(Set.copyOf(exact), Set.copyOf(namespaces));
    }

    public static Optional<String> validate(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.of("expected a dimension id such as 'modid:dimension' or a namespace wildcard such as 'modid:*'");
        }
        String rule = raw.trim();
        if (rule.endsWith(":*")) {
            String namespace = rule.substring(0, rule.length() - 2);
            return NAMESPACE.matcher(namespace).matches()
                    ? Optional.empty()
                    : Optional.of("namespace must contain lowercase letters, digits, '.', '_' or '-'");
        }
        if (rule.indexOf(':') <= 0 || rule.indexOf(':') != rule.lastIndexOf(':')
                || ResourceLocation.tryParse(rule) == null) {
            return Optional.of("expected a valid dimension id in namespace:path form");
        }
        return Optional.empty();
    }

    public static Optional<String> blockedReason(ServerLevel level) {
        ResourceLocation id = level.dimension().location();
        CompiledRules current = rules;
        if (current.matches(id)) {
            return Optional.of("dimension " + id + " is blacklisted");
        }
        if (CobblemonRaidDensCompat.isRaidDimension(level)
                && !RustlingSpotsServerConfig.GENERAL.allowCobblemonRaidDenDimensions()) {
            return Optional.of("Cobblemon Raid Dens dimensions are disabled");
        }
        return Optional.empty();
    }

    public static boolean allows(ServerLevel level) {
        return blockedReason(level).isEmpty();
    }

    record CompiledRules(Set<ResourceLocation> exact, Set<String> namespaces) {
        boolean matches(ResourceLocation id) {
            return exact.contains(id) || namespaces.contains(id.getNamespace());
        }
    }
}
