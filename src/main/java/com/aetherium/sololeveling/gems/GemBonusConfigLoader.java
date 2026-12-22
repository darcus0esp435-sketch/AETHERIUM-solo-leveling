package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Lee tablas de atributos, rarezas y rangos sin introducir valores de balance implícitos. */
public final class GemBonusConfigLoader {
    private final AetheriumSoloLeveling plugin;

    public GemBonusConfigLoader(AetheriumSoloLeveling plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public int loadInto(GemBonusProfileRegistry registry) {
        Objects.requireNonNull(registry, "registry");
        registry.clear();
        List<Map<?, ?>> entries = plugin.getConfig().getMapList("gem-bonuses.profiles");
        int loaded = 0;
        for (int index = 0; index < entries.size(); index++) {
            Map<?, ?> entry = entries.get(index);
            String prefix = "gem-bonuses.profiles[" + index + "]";
            try {
                int minimum = requiredInteger(entry, "min-gem-level");
                int maximum = requiredInteger(entry, "max-gem-level");
                Map<String, Double> attributes = readStringWeights(entry.get("attribute-weights"), "attribute-weights");
                Map<BonusRarity, Double> rarities = readRarityWeights(entry.get("rarity-weights"));
                Map<BonusRarity, GemBonusProfile.PercentRange> ranges = readRanges(entry.get("percentage-ranges"));
                registry.register(minimum, maximum, new GemBonusProfile(attributes, rarities, ranges));
                loaded++;
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("Tabla de bonificaciones inválida en " + prefix
                        + ": " + exception.getMessage(), exception);
            }
        }
        return loaded;
    }

    private static Map<String, Double> readStringWeights(Object raw, String field) {
        if (!(raw instanceof Map<?, ?> map)) throw new IllegalArgumentException(field + " debe ser una tabla");
        Map<String, Double> result = new LinkedHashMap<>();
        map.forEach((key, value) -> result.put(String.valueOf(key), number(value, field)));
        return result;
    }

    private static Map<BonusRarity, Double> readRarityWeights(Object raw) {
        if (!(raw instanceof Map<?, ?> map)) throw new IllegalArgumentException("rarity-weights debe ser una tabla");
        Map<BonusRarity, Double> result = new EnumMap<>(BonusRarity.class);
        map.forEach((key, value) -> result.put(
                BonusRarity.valueOf(String.valueOf(key).toUpperCase()), number(value, "rareza")));
        return result;
    }

    private static Map<BonusRarity, GemBonusProfile.PercentRange> readRanges(Object raw) {
        if (!(raw instanceof Map<?, ?> map)) throw new IllegalArgumentException("percentage-ranges debe ser una tabla");
        Map<BonusRarity, GemBonusProfile.PercentRange> result = new EnumMap<>(BonusRarity.class);
        map.forEach((key, value) -> {
            if (!(value instanceof Map<?, ?> range)) {
                throw new IllegalArgumentException("El rango de " + key + " debe contener min y max");
            }
            int minimum = requiredInteger(range, "min");
            int maximum = requiredInteger(range, "max");
            result.put(BonusRarity.valueOf(String.valueOf(key).toUpperCase()),
                    new GemBonusProfile.PercentRange(minimum, maximum));
        });
        return result;
    }

    private static int requiredInteger(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof Number number) || number.doubleValue() != number.intValue()) {
            throw new IllegalArgumentException(key + " debe ser entero");
        }
        return number.intValue();
    }

    private static double number(Object value, String field) {
        if (!(value instanceof Number number) || !Double.isFinite(number.doubleValue())) {
            throw new IllegalArgumentException(field + " debe ser numérico");
        }
        return number.doubleValue();
    }
}
