package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.integration.SoloLevelingMobKillEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/** Uses the authoritative level supplied by AETHERIUM-MOB-LEVELS for gem drop rolls. */
public final class ExternalMobLevelDropListener implements Listener {
    private final GemDropProfileRegistry profiles;
    private final GemDropRollService roller;
    private final GemDropService drops;

    public ExternalMobLevelDropListener(GemDropProfileRegistry profiles, GemDropRollService roller, GemDropService drops) {
        this.profiles = profiles;
        this.roller = roller;
        this.drops = drops;
    }

    @EventHandler
    public void onMobKilled(SoloLevelingMobKillEvent event) {
        int level = event.getMobLevel();
        if (level < 1 || event.getMob().isDead()) return;
        profiles.find(event.getMob().getType(), level).ifPresent(rule ->
                roller.roll(level, rule.profile(), rule.bonusFactory())
                        .ifPresent(gem -> drops.drop(event.getMob().getLocation(), level, gem)));
    }
}
