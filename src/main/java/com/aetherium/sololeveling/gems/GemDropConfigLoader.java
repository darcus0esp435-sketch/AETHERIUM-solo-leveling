package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import org.bukkit.entity.EntityType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Carga perfiles de drop y exige tablas de bonus para todo nivel de gema superior a 100. */
public final class GemDropConfigLoader {
    private final AetheriumSoloLeveling plugin;

    public GemDropConfigLoader(AetheriumSoloLeveling plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public int loadInto(
            GemDropProfileRegistry registry,
            GemBonusProfileRegistry bonusProfiles,
            GemBonusRollService bonusRollService) {
        Objects.requireNonNull(registry, "registry");
        Objects.requireNonNull(bonusProfiles, "bonusProfiles");
        Objects.requireNonNull(bonusRollService, "bonusRollService");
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
                int smallestOffset = offsets.keySet().stream().filter(value -> value < 0)
                        .mapToInt(Integer::intValue).min().orElse(0);
                int largestOffset = offsets.keySet().stream().filter(value -> value > 0)
                        .mapToInt(Integer::intValue).max().orElse(0);
                int minimumGemLevel = Math.max(1, minimumLevel + smallestOffset);
                int maximumGemLevel = maximumLevel + largestOffset;
                int requiredBonusMinimum = Math.max(101, minimumGemLevel);
                if (requiredBonusMinimum <= maximumGemLevel
                        && !bonusProfiles.covers(requiredBonusMinimum, maximumGemLevel)) {
                    throw new IllegalArgumentException("Falta una tabla de bonificaciones secundaria para todos los niveles "
                            + requiredBonusMinimum + "–" + maximumGemLevel);
                }

                registry.register(entityType, minimumLevel, maximumLevel, profile,
                        gemLevel -> bonusRollService.generateForLevel(gemLevel, bonusProfiles));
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
        if (!(value instanceof Number number) || number.doubleValue() != number.intValue()) {
            throw new IllegalArgumentException(key + " debe ser entero");
        }
        return number.intValue();
    }

    private static double requiredNumber(Map<?, ?> map, String key) {
        return asDouble(map.get(key), key);
    }

    private static double asDouble(Object value, String field) {
        if (!(value instanceof Number number)) throw new IllegalArgumentException(field + " debe ser numérico");
        return number.doubleValue();
    }
}
