package com.aetherium.sololeveling.gems;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class GemIdentityListener implements Listener {
    private final JavaPlugin plugin;
    private final GemItemService items;
    private final GemIdentityRegistry identities;
    private final GemLoadoutService loadout;

    public GemIdentityListener(JavaPlugin plugin, GemItemService items, GemIdentityRegistry identities,
                               GemLoadoutService loadout) {
        this.plugin = plugin;
        this.items = items;
        this.identities = identities;
        this.loadout = loadout;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            Set<UUID> seen = new HashSet<>();
            for (int slot = 0; slot < GemLoadoutService.SLOT_COUNT; slot++) {
                var equipped = loadout.getSlotItem(player, slot).flatMap(items::readGem);
                if (equipped.isEmpty()) continue;
                UUID id = equipped.get().id();
                if (!seen.add(id) || !identities.claim(id, player.getUniqueId())) {
                    loadout.clearInvalidSlot(player, slot);
                    player.sendMessage("§cUna gema equipada con identidad duplicada fue retirada.");
                }
            }

            ItemStack[] contents = player.getInventory().getContents();
            for (int slot = 0; slot < contents.length; slot++) {
                var gem = items.readGem(contents[slot]);
                if (gem.isEmpty()) continue;
                UUID id = gem.get().id();
                if (!seen.add(id) || !identities.claim(id, player.getUniqueId())) {
                    player.getInventory().setItem(slot, null);
                    player.sendMessage("§cSe detectó una copia de una gema y fue retirada para proteger su identidad.");
                    plugin.getLogger().warning("Copia de gema " + id + " retirada del inventario de " + player.getUniqueId());
                }
            }
            player.updateInventory();
        });
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Item item = event.getItem();
        var gem = items.readGem(item.getItemStack());
        if (gem.isEmpty()) return;
        if (!identities.claim(gem.get().id(), player.getUniqueId())) {
            event.setCancelled(true);
            item.remove();
            player.sendMessage("§cEsta gema ya pertenece a otra identidad y la copia fue anulada.");
            plugin.getLogger().warning("Copia de gema " + gem.get().id() + " anulada al recogerla por " + player.getUniqueId());
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        var gem = items.readGem(event.getItemDrop().getItemStack());
        if (gem.isEmpty()) return;
        UUID id = gem.get().id();
        Player player = event.getPlayer();
        boolean stillOwned = loadout.getEquipped(player).stream().anyMatch(equipped -> equipped.id().equals(id));
        if (!stillOwned) {
            for (ItemStack item : player.getInventory().getContents()) {
                if (items.readGem(item).map(other -> other.id().equals(id)).orElse(false)) {
                    stillOwned = true;
                    break;
                }
            }
        }
        if (!stillOwned) identities.release(id, player.getUniqueId());
    }
}
