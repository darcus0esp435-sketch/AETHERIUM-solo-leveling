package com.aetherium.sololeveling.integration;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** Local Solo Leveling event relayed from AETHERIUM-MOB-LEVELS. */
public final class SoloLevelingMobKillEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final LivingEntity mob;
    private final Player killer;
    private final int mobLevel;
    private final String mobRank;
    private final double effectiveXpMultiplier;

    public SoloLevelingMobKillEvent(@NotNull LivingEntity mob, @NotNull Player killer,
                                    int mobLevel, @NotNull String mobRank, double effectiveXpMultiplier) {
        this.mob = mob;
        this.killer = killer;
        this.mobLevel = mobLevel;
        this.mobRank = mobRank;
        this.effectiveXpMultiplier = effectiveXpMultiplier;
    }
    @NotNull public LivingEntity getMob() { return mob; }
    @NotNull public Player getKiller() { return killer; }
    public int getMobLevel() { return mobLevel; }
    @NotNull public String getMobRank() { return mobRank; }
    public double getEffectiveXpMultiplier() { return effectiveXpMultiplier; }
    @NotNull @Override public HandlerList getHandlers() { return HANDLERS; }
    @NotNull public static HandlerList getHandlerList() { return HANDLERS; }
}
