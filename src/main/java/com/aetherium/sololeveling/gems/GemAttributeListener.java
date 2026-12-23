package com.aetherium.sololeveling.gems;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class GemAttributeListener implements Listener {
    private final GemLoadoutService loadout;
    private final GemAttributeService attributes;
    private final JavaPlugin plugin;

    public GemAttributeListener(JavaPlugin plugin, GemLoadoutService loadout, GemAttributeService attributes) {
        this.plugin = plugin;
        this.loadout = loadout;
        this.attributes = attributes;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        refreshNextTick(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        refreshNextTick(event.getPlayer());
    }

    private void refreshNextTick(Player player) {
        plugin.getServer().getScheduler().runTask(plugin,
                () -> attributes.refresh(player, loadout.getEquipped(player)));
    }
}
