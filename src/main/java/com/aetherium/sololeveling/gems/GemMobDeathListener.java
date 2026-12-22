package com.aetherium.sololeveling.gems;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.OptionalInt;

/** Añade drops de gemas a la muerte de mobs vanilla o personalizados con nivel y perfil registrados. */
public final class GemMobDeathListener implements Listener {
    private final MobLevelService mobLevels;
    private final GemDropProfileRegistry profiles;
    private final GemDropRollService roller;
    private final GemDropService drops;

    public GemMobDeathListener(
            MobLevelService mobLevels,
            GemDropProfileRegistry profiles,
            GemDropRollService roller,
            GemDropService drops) {
        this.mobLevels = Objects.requireNonNull(mobLevels, "mobLevels");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.roller = Objects.requireNonNull(roller, "roller");
        this.drops = Objects.requireNonNull(drops, "drops");
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        var mob = event.getEntity();
        if (mob instanceof Player) return;
        OptionalInt mobLevel = mobLevels.getLevel(mob);
        if (mobLevel.isEmpty()) return;

        profiles.find(mob.getType(), mobLevel.getAsInt()).ifPresent(rule ->
                roller.roll(mobLevel.getAsInt(), rule.profile(), rule.bonusFactory())
                        .ifPresent(gem -> drops.drop(mob.getLocation(), mobLevel.getAsInt(), gem)));
    }
}
