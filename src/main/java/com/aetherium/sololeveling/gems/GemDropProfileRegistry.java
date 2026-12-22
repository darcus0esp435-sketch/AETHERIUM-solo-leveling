package com.aetherium.sololeveling.gems;

import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

/** Registro de perfiles por especie y tramo de nivel; no define tasas por defecto. */
public final class GemDropProfileRegistry {
    private final List<DropRule> rules = new ArrayList<>();

    public synchronized void register(
            EntityType entityType,
            int minimumMobLevel,
            int maximumMobLevel,
            GemDropProfile profile,
            IntFunction<List<SecondaryBonus>> bonusFactory) {
        Objects.requireNonNull(entityType, "entityType");
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(bonusFactory, "bonusFactory");
        if (minimumMobLevel < 1 || maximumMobLevel < minimumMobLevel) {
            throw new IllegalArgumentException("Tramo de nivel de mob inválido");
        }
        boolean overlaps = rules.stream().anyMatch(rule ->
                rule.entityType() == entityType
                        && minimumMobLevel <= rule.maximumMobLevel()
                        && maximumMobLevel >= rule.minimumMobLevel());
        if (overlaps) throw new IllegalArgumentException("Ya existe un perfil superpuesto para esa especie y nivel");

        rules.add(new DropRule(entityType, minimumMobLevel, maximumMobLevel, profile, bonusFactory));
        rules.sort(Comparator.comparing((DropRule rule) -> rule.entityType().name())
                .thenComparingInt(DropRule::minimumMobLevel));
    }

    public synchronized Optional<DropRule> find(EntityType entityType, int mobLevel) {
        return rules.stream()
                .filter(rule -> rule.entityType() == entityType
                        && mobLevel >= rule.minimumMobLevel()
                        && mobLevel <= rule.maximumMobLevel())
                .findFirst();
    }

    public synchronized void clear() {
        rules.clear();
    }

    public record DropRule(
            EntityType entityType,
            int minimumMobLevel,
            int maximumMobLevel,
            GemDropProfile profile,
            IntFunction<List<SecondaryBonus>> bonusFactory) {}
}
