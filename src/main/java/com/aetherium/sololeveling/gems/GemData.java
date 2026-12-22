package com.aetherium.sololeveling.gems;

import java.util.Objects;

/**
 * Datos lógicos de una gema. La identidad persistente del objeto se añadirá
 * mediante PersistentDataContainer en GemItemService.
 */
public record GemData(GemType type, int level) {
    public GemData {
        Objects.requireNonNull(type, "type");
        if (level < 1) {
            throw new IllegalArgumentException("El nivel de una gema debe ser >= 1");
        }
    }

    public double primaryBonusPercent() {
        return level * 0.5D;
    }

    public String displayName() {
        return type.displayName() + " — Nivel " + level;
    }
}
