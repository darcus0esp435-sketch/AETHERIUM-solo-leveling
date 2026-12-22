package com.aetherium.sololeveling.gems;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Ejecuta una tirada independiente por cada bonificación requerida.
 * Las tablas y probabilidades se inyectan desde configuración cuando estén aprobadas.
 */
public final class GemBonusGenerator {
    public List<SecondaryBonus> generateForLevel(int gemLevel, Supplier<SecondaryBonus> independentRoll) {
        if (gemLevel < 1) throw new IllegalArgumentException("El nivel debe ser >= 1");
        Objects.requireNonNull(independentRoll, "independentRoll");

        int count;
        if (gemLevel <= 100) count = 0;
        else if (gemLevel <= 150) count = 1;
        else if (gemLevel <= 200) count = 2;
        else count = 3;

        List<SecondaryBonus> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(Objects.requireNonNull(independentRoll.get(),
                    "Cada tirada debe producir una bonificación"));
        }
        return List.copyOf(result);
    }
}
