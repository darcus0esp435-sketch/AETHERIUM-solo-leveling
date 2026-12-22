package com.aetherium.sololeveling.gems;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Reglas de dominio de fusión. El adaptador Bukkit debe validar y retirar los
 * ItemStack reales únicamente después de recibir un resultado válido.
 */
public final class GemFusionService {
    private final RandomGenerator random;

    public GemFusionService(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public FusionOutcome fuse(
            List<GemInstance> materials,
            double configuredBaseChance,
            boolean vipCatalystPresent,
            java.util.function.Function<List<GemInstance>, GemInstance> upgradedGemFactory) {

        Objects.requireNonNull(materials, "materials");
        Objects.requireNonNull(upgradedGemFactory, "upgradedGemFactory");
        List<GemInstance> gems = List.copyOf(materials);

        if (gems.size() != 5) throw new IllegalArgumentException("La fusión requiere exactamente cinco gemas");
        if (gems.stream().map(GemInstance::id).distinct().count() != 5) {
            throw new IllegalArgumentException("No se puede usar dos veces la misma gema");
        }
        if (configuredBaseChance < 0 || configuredBaseChance > 1 || Double.isNaN(configuredBaseChance)) {
            throw new IllegalArgumentException("La probabilidad base debe estar entre 0 y 1");
        }
        int inputLevel = gems.getFirst().data().level();
        if (gems.stream().anyMatch(g -> g.data().level() != inputLevel)) {
            throw new IllegalArgumentException("Las cinco gemas deben tener el mismo nivel");
        }
        // En la Fusión Tradicional (materiales de nivel 1 a 49) se exige el mismo tipo.
        if (inputLevel < 50 && gems.stream().anyMatch(g -> g.data().type() != gems.getFirst().data().type())) {
            throw new IllegalArgumentException("La Fusión Tradicional requiere cinco gemas del mismo tipo");
        }

        // El catalizador VIP agrega +50 puntos porcentuales; el máximo es 100%.
        double finalChance = Math.min(1.0, configuredBaseChance + (vipCatalystPresent ? 0.50 : 0.0));
        if (random.nextDouble() < finalChance) {
            GemInstance created = Objects.requireNonNull(upgradedGemFactory.apply(gems),
                    "La fábrica debe crear la gema resultante");
            if (created.data().level() != inputLevel + 1) {
                throw new IllegalStateException("La fusión debe producir exactamente el siguiente nivel");
            }
            return new FusionOutcome(true, gems, Optional.empty(), Optional.of(created),
                    vipCatalystPresent, "BENDICIÓN DE LA CREACIÓN",
                    "¡La fusión tuvo éxito! Has obtenido " + created.displayName() + ".");
        }

        GemInstance mercyGem = gems.stream()
                .min(Comparator.comparingInt((GemInstance g) -> g.data().level())
                        .thenComparing(g -> g.id().toString()))
                .orElseThrow();
        List<GemInstance> consumed = gems.stream()
                .filter(g -> !g.id().equals(mercyGem.id())).toList();

        return new FusionOutcome(false, consumed, Optional.of(mercyGem), Optional.empty(),
                vipCatalystPresent, "LA MISERICORDIA DE LOS DIOSES",
                "La fusión ha fallado. Cuatro gemas se han perdido, pero los dioses han conservado "
                        + mercyGem.displayName() + ", la gema de menor nivel, por misericordia divina.");
    }
}
