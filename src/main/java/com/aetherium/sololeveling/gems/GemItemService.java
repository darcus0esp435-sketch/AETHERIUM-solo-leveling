package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Optional;

/**
 * Creates and identifies authentic gem items. Display names are never used
 * as identity; the namespaced persistent data keys are authoritative.
 */
public final class GemItemService {
    private final NamespacedKey typeKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey markerKey;

    public GemItemService(AetheriumSoloLeveling plugin) {
        this.typeKey = new NamespacedKey(plugin, "gem_type");
        this.levelKey = new NamespacedKey(plugin, "gem_level");
        this.markerKey = new NamespacedKey(plugin, "aetherium_gem");
    }

    public ItemStack createGem(GemData gem) {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(gem.displayName(), NamedTextColor.LIGHT_PURPLE));
        meta.lore(List.of(
                Component.text(gem.type().primaryEffect(), NamedTextColor.GRAY),
                Component.text("Beneficio principal: +" + format(gem.primaryBonusPercent()) + "%", NamedTextColor.GREEN),
                Component.text("Objeto de AETHERIUM", NamedTextColor.DARK_PURPLE)
        ));

        meta.getPersistentDataContainer().set(markerKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, gem.type().name());
        meta.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, gem.level());
        item.setItemMeta(meta);
        return item;
    }

    public Optional<GemData> readGem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Optional.empty();
        }

        var pdc = item.getItemMeta().getPersistentDataContainer();
        Byte marker = pdc.get(markerKey, PersistentDataType.BYTE);
        String typeName = pdc.get(typeKey, PersistentDataType.STRING);
        Integer level = pdc.get(levelKey, PersistentDataType.INTEGER);

        if (marker == null || marker != (byte) 1 || typeName == null || level == null || level < 1) {
            return Optional.empty();
        }

        try {
            return Optional.of(new GemData(GemType.valueOf(typeName), level));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private String format(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : Double.toString(value).replace('.', ',');
    }
}
