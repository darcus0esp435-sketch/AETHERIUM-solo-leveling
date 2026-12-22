package com.aetherium.sololeveling.gems;

import org.bukkit.Location;
import org.bukkit.entity.Item;

import java.util.Objects;

/**
 * Publica una gema en el mundo. El nivel del mob y la gema se reciben desde
 * el sistema externo que los conoce; este servicio no inventa niveles ni tasas.
 */
public final class GemDropService {
    private final GemItemService gemItems;
    private final GemAnnouncementService announcements;

    public GemDropService(GemItemService gemItems, GemAnnouncementService announcements) {
        this.gemItems = Objects.requireNonNull(gemItems, "gemItems");
        this.announcements = Objects.requireNonNull(announcements, "announcements");
    }

    /**
     * Suelta una gema sin propietario ni protección: cualquier jugador puede recogerla.
     * La tirada de drop y la selección de nivel/tipo se realizan antes de llamar este método.
     */
    public Item drop(Location location, int sourceMobLevel, GemInstance gem) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(gem, "gem");
        if (sourceMobLevel < 1) {
            throw new IllegalArgumentException("El nivel del mob debe ser >= 1");
        }

        if (gem.data().level() > sourceMobLevel + 3) {
            throw new IllegalArgumentException("Una gema no puede superar al mob por más de tres niveles");
        }

        Item item = location.getWorld().dropItemNaturally(location, gemItems.createItem(gem));
        item.setPickupDelay(0);
        item.setUnlimitedLifetime(true);
        announcements.announceDrop(gem, sourceMobLevel);
        return item;
    }
}
