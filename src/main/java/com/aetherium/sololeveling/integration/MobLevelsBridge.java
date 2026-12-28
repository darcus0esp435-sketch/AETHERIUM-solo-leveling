package com.aetherium.sololeveling.integration;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

/**
 * Optional, reflection-based bridge. The external event class is resolved from
 * the Mob Levels plugin classloader, avoiding a bundled duplicate API class.
 */
public final class MobLevelsBridge implements Listener {
    private static final String PLUGIN_NAME = "AETHERIUM-MOB-LEVELS";
    private static final String EVENT_CLASS =
            "com.aetherium.moblevels.api.events.MobKilledByPlayerEvent";
    private final AetheriumSoloLeveling plugin;

    public MobLevelsBridge(AetheriumSoloLeveling plugin) {
        this.plugin = plugin;
    }

    @SuppressWarnings("unchecked")
    public boolean register() {
        Plugin mobLevels = Bukkit.getPluginManager().getPlugin(PLUGIN_NAME);
        if (mobLevels == null || !mobLevels.isEnabled()) {
            plugin.getLogger().info("AETHERIUM-MOB-LEVELS no detectado; puente opcional inactivo.");
            return false;
        }
        try {
            Class<?> raw = Class.forName(EVENT_CLASS, true, mobLevels.getClass().getClassLoader());
            Class<? extends Event> eventType = (Class<? extends Event>) raw.asSubclass(Event.class);
            Bukkit.getPluginManager().registerEvent(eventType, this, EventPriority.MONITOR,
                    (listener, event) -> relay(event), plugin, true);
            plugin.getLogger().info("Puente con AETHERIUM-MOB-LEVELS conectado.");
            return true;
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            plugin.getLogger().severe("No se pudo registrar el puente Mob Levels: " + exception.getMessage());
            return false;
        }
    }

    private void relay(Event event) {
        try {
            var type = event.getClass();
            var mob = (org.bukkit.entity.LivingEntity) type.getMethod("getMob").invoke(event);
            var killer = (org.bukkit.entity.Player) type.getMethod("getKiller").invoke(event);
            int level = ((Number) type.getMethod("getMobLevel").invoke(event)).intValue();
            String rank = String.valueOf(type.getMethod("getMobRank").invoke(event));
            double multiplier = ((Number) type.getMethod("getEffectiveXpMultiplier").invoke(event)).doubleValue();
            Bukkit.getPluginManager().callEvent(
                    new SoloLevelingMobKillEvent(mob, killer, level, rank, multiplier));
        } catch (ReflectiveOperationException | ClassCastException exception) {
            plugin.getLogger().warning("Evento de Mob Levels incompatible: " + exception.getMessage());
        }
    }
}
