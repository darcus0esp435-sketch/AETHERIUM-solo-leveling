package com.aetherium.sololeveling.gems;

import java.util.Objects;

/** Una bonificación secundaria; cada instancia se genera de forma independiente. */
public record SecondaryBonus(String attribute, BonusRarity rarity, int percentage) {
    public SecondaryBonus {
        if (attribute == null || attribute.isBlank()) {
            throw new IllegalArgumentException("El atributo no puede estar vacío");
        }
        Objects.requireNonNull(rarity, "rarity");
        if (percentage < rarity.minimumPercent() || percentage > rarity.maximumPercent()) {
            throw new IllegalArgumentException("El porcentaje no corresponde a la rareza " + rarity.displayName());
        }
    }

    public String displayText() {
        return attribute + " +" + percentage + "% (" + rarity.displayName() + ")";
    }
}
