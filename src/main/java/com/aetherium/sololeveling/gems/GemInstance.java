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

        int level = data.level();
        int expected;
        if (level <= 100) expected = 0;
        else if (level <= 150) expected = 1;
        else if (level <= 200) expected = 2;
        else expected = 3;

        if (secondaryBonuses.size() != expected) {
            throw new IllegalArgumentException("Una gema de nivel " + level
                    + " debe tener exactamente " + expected + " bonificaciones secundarias");
        }
    }

    public String displayName() {
        return data.displayName();
    }
}
