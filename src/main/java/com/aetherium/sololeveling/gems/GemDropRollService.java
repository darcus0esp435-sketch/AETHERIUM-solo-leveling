package com.aetherium.sololeveling.gems;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.random.RandomGenerator;

/** Ejecuta tiradas separadas para drop, tipo y nivel de gema. */
public final class GemDropRollService {
    private final RandomGenerator random;

    public GemDropRollService(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public Optional<GemInstance> roll(
            int mobLevel,
            GemDropProfile profile,
            IntFunction<java.util.List<SecondaryBonus>> bonusFactory) {
        if (mobLevel < 1) throw new IllegalArgumentException("El nivel del mob debe ser >= 1");
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(bonusFactory, "bonusFactory");

        // Tirada 1: ¿cae una gema?
        if (random.nextDouble() >= profile.dropChance()) return Optional.empty();

        // Tirada 2: ¿qué tipo de gema cae?
        GemType type = weightedChoice(profile.typeWeights());

        // Tirada 3: ¿qué nivel tiene respecto al mob?
        int offset = weightedChoice(profile.levelOffsetWeights());
        int gemLevel = Math.max(1, mobLevel + offset);

        return Optional.of(new GemInstance(
                UUID.randomUUID(),
                new GemData(type, gemLevel),
                Objects.requireNonNull(bonusFactory.apply(gemLevel), "bonusFactory result")));
    }

    private <T extends Comparable<? super T>> T weightedChoice(Map<T, Double> weights) {
        double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        double selected = random.nextDouble() * total;
        double cumulative = 0.0;
        for (Map.Entry<T, Double> entry : weights.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()).toList()) {
            cumulative += entry.getValue();
            if (selected < cumulative) return entry.getKey();
        }
        return weights.keySet().stream().max(Comparable::compareTo).orElseThrow();
    }
}
