package com.aetherium.moblevels.listeners;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.api.events.MobKilledByPlayerEvent;
import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.projectiles.ProjectileSource;

/**
 * Combat visuals, achievement tracking and Solo Leveling bridge event.
 */
public final class CombatListener implements Listener {

    private final AetheriumMobLevels plugin;

    public CombatListener(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (!plugin.getLevelManager().hasLevel(target)) return;

        Player player = resolvePlayerDamager(event);
        if (player == null) return;

        double damage = event.getFinalDamage();
        var maxH = target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        boolean critical = (maxH != null && damage >= maxH.getValue() * 0.15)
                || event.getDamager() instanceof Projectile;

        plugin.getDamageIndicatorManager().spawn(target, damage, critical);

        MobRank rank = plugin.getLevelManager().getRank(target);
        if (rank != null) {
            plugin.getBossBarManager().onCombat(player, target);
            if (plugin.getAchievementManager().isEnabled()) {
                plugin.getAchievementManager().recordDamage(player, damage, rank);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!plugin.getLevelManager().hasLevel(entity)) return;

        Player killer = entity.getKiller();
        if (killer == null) return;

        MobProfile profile = plugin.getLevelManager().getProfile(entity);
        if (profile == null) return;

        MobRank rank = profile.getRank();
        int level = profile.getLevel();

        if (plugin.getAchievementManager().isEnabled()) {
            plugin.getAchievementManager().recordKill(killer, rank);
        }

        double xpMult = plugin.getStatManager().getXpMultiplier(level, rank);
        MobKilledByPlayerEvent bridge = new MobKilledByPlayerEvent(entity, killer, level, rank, xpMult);
        Bukkit.getPluginManager().callEvent(bridge);
    }

    private Player resolvePlayerDamager(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player p) return p;
        if (event.getDamager() instanceof Projectile proj) {
            ProjectileSource src = proj.getShooter();
            if (src instanceof Player p) return p;
        }
        return null;
    }
}
