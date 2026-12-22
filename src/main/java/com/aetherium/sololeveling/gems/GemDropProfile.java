package com.aetherium.sololeveling.gems;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Perfil configurable de drop. No contiene porcentajes predeterminados:
 * cada tabla debe ser definida por el balance del servidor.
 */
public record GemDropProfile(
        double dropChance,
        Map<GemType, Double> typeWeights,
        Map<Integer, Double> levelOffsetWeights) {

    public GemDropProfile {
        if (!Double.isFinite(dropChance) || dropChance < 0.0 || dropChance > 1.0) {
            throw new IllegalArgumentException("La probabilidad de drop debe estar entre 0 y 1");
        }
        Objects.requireNonNull(typeWeights, "typeWeights");
        Objects.requireNonNull(levelOffsetWeights, "levelOffsetWeights");

        Map<GemType, Double> types = new LinkedHashMap<>();
        typeWeights.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    Objects.requireNonNull(entry.getKey(), "tipo de gema");
                    validateWeight(entry.getValue());
                    if (entry.getValue() > 0.0) types.put(entry.getKey(), entry.getValue());
                });

        Map<Integer, Double> offsets = new LinkedHashMap<>();
        levelOffsetWeights.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    Integer offset = Objects.requireNonNull(entry.getKey(), "desplazamiento de nivel");
                    validateWeight(entry.getValue());
                    if (offset > 3) {
                        throw new IllegalArgumentException("Una gema no puede superar al mob por más de tres niveles");
                    }
                    if (entry.getValue() > 0.0) offsets.put(offset, entry.getValue());
                });

        if (types.isEmpty()) throw new IllegalArgumentException("Debe existir al menos un tipo con peso positivo");
        if (offsets.isEmpty()) throw new IllegalArgumentException("Debe existir al menos un nivel con peso positivo");
        typeWeights = Map.copyOf(types);
        levelOffsetWeights = Map.copyOf(offsets);
    }

    private static void validateWeight(Double weight) {
        if (weight == null || !Double.isFinite(weight) || weight < 0.0) {
            throw new IllegalArgumentException("Los pesos deben ser números finitos no negativos");
        }
    }
}
