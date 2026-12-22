package com.aetherium.sololeveling.gems;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.random.RandomGenerator;

/** Genera cada bonificación con tiradas independientes de atributo, rareza y porcentaje. */
public final class GemBonusRollService {
    private final RandomGenerator random;
    private final GemBonusGenerator countGenerator = new GemBonusGenerator();

    public GemBonusRollService(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public List<SecondaryBonus> generateForLevel(int gemLevel, GemBonusProfileRegistry profiles) {
        Objects.requireNonNull(profiles, "profiles");
        if (gemLevel <= 100) return countGenerator.generateForLevel(gemLevel, () -> {
            throw new IllegalStateException("No se esperan bonificaciones antes del nivel 101");
        });
        GemBonusProfile profile = profiles.find(gemLevel).orElseThrow(() ->
                new IllegalStateException("No hay tabla de bonificaciones configurada para la gema nivel " + gemLevel));
        return countGenerator.generateForLevel(gemLevel, () -> roll(profile));
    }

    public SecondaryBonus roll(GemBonusProfile profile) {
        Objects.requireNonNull(profile, "profile");
        String attribute = weightedChoice(profile.attributeWeights());
        BonusRarity rarity = weightedChoice(profile.rarityWeights());
        GemBonusProfile.PercentRange range = profile.percentageRanges().get(rarity);
        int percentage = random.nextInt(range.minimum(), range.maximum() + 1);
        return new SecondaryBonus(attribute, rarity, percentage);
    }

    private <T> T weightedChoice(Map<T, Double> weights) {
        double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        double selected = random.nextDouble() * total;
        double cumulative = 0;
        for (Map.Entry<T, Double> entry : weights.entrySet()) {
            cumulative += entry.getValue();
            if (selected < cumulative) return entry.getKey();
        }
        throw new IllegalStateException("No se pudo completar la tirada ponderada");
    }
}
