package com.aetherium.sololeveling.gems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Tabla de bonificaciones por tramo de nivel de gema. */
public final class GemBonusProfileRegistry {
    private final List<Rule> rules = new ArrayList<>();

    public synchronized void register(int minimumLevel, int maximumLevel, GemBonusProfile profile) {
        if (minimumLevel < 101 || maximumLevel < minimumLevel) {
            throw new IllegalArgumentException("El tramo de bonificaciones debe comenzar en nivel 101 o superior");
        }
        Objects.requireNonNull(profile, "profile");
        boolean overlaps = rules.stream().anyMatch(rule ->
                minimumLevel <= rule.maximumLevel() && maximumLevel >= rule.minimumLevel());
        if (overlaps) throw new IllegalArgumentException("Hay tramos de bonificaciones superpuestos");
        rules.add(new Rule(minimumLevel, maximumLevel, profile));
        rules.sort(Comparator.comparingInt(Rule::minimumLevel));
    }

    public synchronized Optional<GemBonusProfile> find(int gemLevel) {
        return rules.stream()
                .filter(rule -> gemLevel >= rule.minimumLevel() && gemLevel <= rule.maximumLevel())
                .map(Rule::profile)
                .findFirst();
    }

    public synchronized boolean covers(int minimumLevel, int maximumLevel) {
        if (minimumLevel > maximumLevel) return true;
        for (int level = minimumLevel; level <= maximumLevel; level++) {
            if (find(level).isEmpty()) return false;
        }
        return true;
    }

    public synchronized void clear() {
        rules.clear();
    }

    private record Rule(int minimumLevel, int maximumLevel, GemBonusProfile profile) {}
}
