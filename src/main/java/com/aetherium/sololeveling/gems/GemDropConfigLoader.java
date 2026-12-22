package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Carga perfiles de drop definidos explícitamente en config.yml. */
public final class GemDropConfigLoader {
    private final AetheriumSoloLeveling plugin;

    public GemDropConfigLoader(AetheriumSoloLeveling plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public int loadInto(GemDropProfileRegistry registry) {
        Objects.requireNonNull(registry, "registry");
        registry.clear();

        List<Map<?, ?>> configuredProfiles = plugin.getConfig().getMapList("gem-drops.profiles");
        int loaded = 0;
        for (int index = 0; index < configuredProfiles.size(); index++) {
            Map<?, ?> entry = configuredProfiles.get(index);
            String prefix = "gem-drops.profiles[" + index + "]";
            try {
                EntityType entityType = EntityType.valueOf(requiredString(entry, "entity").toUpperCase());
                int minimumLevel = requiredInteger(entry, "min-mob-level");
                int maximumLevel = requiredInteger(entry, "max-mob-level");
                double dropChance = requiredNumber(entry, "drop-chance");

                Map<GemType, Double> typeWeights = new EnumMap<>(GemType.class);
                Object rawTypes = entry.get("type-weights");
                if (!(rawTypes instanceof Map<?, ?> types)) {
                    throw new IllegalArgumentException("type-weights debe ser una tabla");
                }
                for (Map.Entry<?, ?> type : types.entrySet()) {
                    GemType gemType = GemType.valueOf(String.valueOf(type.getKey()).toUpperCase());
                    typeWeights.put(gemType, asDouble(type.getValue(), "peso de " + gemType));
                }

                Map<Integer, Double> offsets = new HashMap<>();
                Object rawOffsets = entry.get("level-offset-weights");
                if (!(rawOffsets instanceof Map<?, ?> configuredOffsets)) {
                    throw new IllegalArgumentException("level-offset-weights debe ser una tabla");
                }
                for (Map.Entry<?, ?> offset : configuredOffsets.entrySet()) {
                    int value = Integer.parseInt(String.valueOf(offset.getKey()));
                    offsets.put(value, asDouble(offset.getValue(), "peso del desplazamiento " + value));
                }

                GemDropProfile profile = new GemDropProfile(dropChance, typeWeights, offsets);
                int largestOffset = offsets.keySet().stream().filter(value -> value > 0)
                        .mapToInt(Integer::intValue).max().orElse(0);
                if (maximumLevel + largestOffset > 100) {
                    throw new IllegalArgumentException(
                            "Por ahora los perfiles automáticos deben producir gemas hasta nivel 100; "
                                    + "los perfiles de nivel superior necesitan la tabla de bonificaciones secundarias");
                }

                registry.register(entityType, minimumLevel, maximumLevel, profile, ignored -> List.of());
                loaded++;
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("Perfil de drop inválido en " + prefix + ": "
                        + exception.getMessage(), exception);
            }
        }
        return loaded;
    }

    private static String requiredString(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            throw new IllegalArgumentException("Falta el campo " + key);
        }
        return String.valueOf(value);
    }

    private static int requiredInteger(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof Number number)) throw new IllegalArgumentException(key + " debe ser entero");
        return number.intValue();
    }

    private static double requiredNumber(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return asDouble(value, key);
    }

    private static double asDouble(Object value, String field) {
        if (!(value instanceof Number number)) throw new IllegalArgumentException(field + " debe ser numérico");
        return number.doubleValue();
    }
}
