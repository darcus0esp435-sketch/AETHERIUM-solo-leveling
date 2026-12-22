package com.aetherium.sololeveling.gems;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Instancia lógica única de una gema, separada de su representación ItemStack. */
public record GemInstance(UUID id, GemData data, List<SecondaryBonus> secondaryBonuses) {
    public GemInstance {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(data, "data");
        secondaryBonuses = List.copyOf(Objects.requireNonNull(secondaryBonuses, "secondaryBonuses"));

        int expected = switch (data.level()) {
            case <= 100 -> 0;
            case <= 150 -> 1;
            case <= 200 -> 2;
            default -> 3;
        };
        if (secondaryBonuses.size() != expected) {
            throw new IllegalArgumentException("Una gema de nivel " + data.level()
                    + " debe tener exactamente " + expected + " bonificaciones secundarias");
        }
    }

    public String displayName() {
        return data.displayName();
    }
}
