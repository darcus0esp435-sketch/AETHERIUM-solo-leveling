package com.aetherium.sololeveling.gems;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import java.util.Objects;

/** Detecta la obtención real de gemas del suelo por cualquier jugador. */
public final class GemPickupListener implements Listener {
    private final GemItemService gemItems;
    private final GemAnnouncementService announcements;

    public GemPickupListener(GemItemService gemItems, GemAnnouncementService announcements) {
        this.gemItems = Objects.requireNonNull(gemItems, "gemItems");
        this.announcements = Objects.requireNonNull(announcements, "announcements");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof org.bukkit.entity.Player player)) return;
        gemItems.readGem(event.getItem().getItemStack())
                .ifPresent(gem -> announcements.announceObtained(player.getName(), gem));
    }
}
