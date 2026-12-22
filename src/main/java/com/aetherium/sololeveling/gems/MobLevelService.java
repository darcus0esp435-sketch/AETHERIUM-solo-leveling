package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.OptionalInt;

/**
 * Puente de niveles para mobs vanilla y personalizados.
 * El sistema que genera/escala los mobs debe escribir el nivel aquí.
 * El valor queda guardado en el PersistentDataContainer de la entidad.
 */
public final class MobLevelService {
    private final NamespacedKey levelKey;

    public MobLevelService(AetheriumSoloLeveling plugin) {
        this.levelKey = new NamespacedKey(Objects.requireNonNull(plugin, "plugin"), "mob_level");
    }

    public void setLevel(LivingEntity mob, int level) {
        Objects.requireNonNull(mob, "mob");
        if (level < 1) throw new IllegalArgumentException("El nivel del mob debe ser >= 1");
        mob.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);
    }

    public OptionalInt getLevel(LivingEntity mob) {
        Objects.requireNonNull(mob, "mob");
        Integer level = mob.getPersistentDataContainer().get(levelKey, PersistentDataType.INTEGER);
        return level == null || level < 1 ? OptionalInt.empty() : OptionalInt.of(level);
    }

    public void clearLevel(LivingEntity mob) {
        Objects.requireNonNull(mob, "mob");
        mob.getPersistentDataContainer().remove(levelKey);
    }
}
