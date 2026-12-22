package com.aetherium.sololeveling.gems;

import java.util.Objects;

/** Una bonificación secundaria; sus límites de porcentaje proceden de la tabla configurada. */
public record SecondaryBonus(String attribute, BonusRarity rarity, int percentage) {
    public SecondaryBonus {
        if (attribute == null || attribute.isBlank()) {
            throw new IllegalArgumentException("El atributo no puede estar vacío");
        }
        Objects.requireNonNull(rarity, "rarity");
        if (percentage < 1 || percentage > 100) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 1 y 100");
        }
    }

    public String displayText() {
        return attribute + " +" + percentage + "% (" + rarity.displayName() + ")";
    }
}
