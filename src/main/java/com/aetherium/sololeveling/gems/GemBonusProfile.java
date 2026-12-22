package com.aetherium.sololeveling.gems;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Tabla explícita para una etapa/tramo; no contiene pesos ni rangos predeterminados. */
public record GemBonusProfile(
        Map<String, Double> attributeWeights,
        Map<BonusRarity, Double> rarityWeights,
        Map<BonusRarity, PercentRange> percentageRanges) {

    public GemBonusProfile {
        Objects.requireNonNull(attributeWeights, "attributeWeights");
        Objects.requireNonNull(rarityWeights, "rarityWeights");
        Objects.requireNonNull(percentageRanges, "percentageRanges");

        Map<String, Double> attributes = new LinkedHashMap<>();
        attributeWeights.forEach((attribute, weight) -> {
            if (attribute == null || attribute.isBlank()) {
                throw new IllegalArgumentException("Los nombres de atributos no pueden estar vacíos");
            }
            validateWeight(weight, "atributo " + attribute);
            if (weight > 0) attributes.put(attribute, weight);
        });
        if (attributes.isEmpty()) throw new IllegalArgumentException("Debe existir al menos un atributo con peso positivo");

        Map<BonusRarity, Double> rarities = new EnumMap<>(BonusRarity.class);
        rarityWeights.forEach((rarity, weight) -> {
            Objects.requireNonNull(rarity, "rareza");
            validateWeight(weight, "rareza " + rarity);
            if (weight > 0) rarities.put(rarity, weight);
        });
        if (rarities.isEmpty()) throw new IllegalArgumentException("Debe existir al menos una rareza con peso positivo");

        Map<BonusRarity, PercentRange> ranges = new EnumMap<>(BonusRarity.class);
        percentageRanges.forEach((rarity, range) -> ranges.put(
                Objects.requireNonNull(rarity, "rareza del rango"),
                Objects.requireNonNull(range, "rango de porcentaje")));
        for (BonusRarity rarity : rarities.keySet()) {
            if (!ranges.containsKey(rarity)) {
                throw new IllegalArgumentException("Falta percentage-ranges para la rareza " + rarity.name());
            }
        }
        attributeWeights = Map.copyOf(attributes);
        rarityWeights = Map.copyOf(rarities);
        percentageRanges = Map.copyOf(ranges);
    }

    private static void validateWeight(Double weight, String field) {
        if (weight == null || !Double.isFinite(weight) || weight < 0) {
            throw new IllegalArgumentException("Peso inválido para " + field);
        }
    }

    public record PercentRange(int minimum, int maximum) {
        public PercentRange {
            if (minimum < 1 || maximum > 100 || minimum > maximum) {
                throw new IllegalArgumentException("El rango de porcentaje debe estar entre 1 y 100");
            }
        }
    }
}
