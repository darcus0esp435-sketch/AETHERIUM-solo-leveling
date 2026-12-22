package com.aetherium.sololeveling.gems;

import com.aetherium.sololeveling.AetheriumSoloLeveling;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Crea y reconoce objetos de gema mediante PersistentDataContainer. */
public final class GemItemService {
    private final NamespacedKey idKey;
    private final NamespacedKey typeKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey bonusesKey;

    public GemItemService(AetheriumSoloLeveling plugin) {
        this.idKey = new NamespacedKey(plugin, "gem_id");
        this.typeKey = new NamespacedKey(plugin, "gem_type");
        this.levelKey = new NamespacedKey(plugin, "gem_level");
        this.bonusesKey = new NamespacedKey(plugin, "gem_bonuses");
    }

    public ItemStack createItem(GemInstance gem) {
        Material material = materialFor(gem.data().type());
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) throw new IllegalStateException("No se pudo crear el metadata de la gema");

        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + gem.displayName());
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + gem.data().type().primaryEffect());
        lore.add(ChatColor.DARK_GRAY + "Identificador: " + gem.id());
        if (!gem.secondaryBonuses().isEmpty()) {
            lore.add(ChatColor.GRAY + "Bonificaciones secundarias:");
            gem.secondaryBonuses().forEach(b -> lore.add(ChatColor.AQUA + b.displayText()));
        }
        meta.setLore(lore);

        PersistentDataContainer data = meta.getPersistentDataContainer();
        data.set(idKey, PersistentDataType.STRING, gem.id().toString());
        data.set(typeKey, PersistentDataType.STRING, gem.data().type().name());
        data.set(levelKey, PersistentDataType.INTEGER, gem.data().level());
        data.set(bonusesKey, PersistentDataType.STRING, encodeBonuses(gem.secondaryBonuses()));
        item.setItemMeta(meta);
        return item;
    }

    public Optional<GemInstance> readGem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return Optional.empty();
        PersistentDataContainer data = item.getItemMeta().getPersistentDataContainer();
        String id = data.get(idKey, PersistentDataType.STRING);
        String type = data.get(typeKey, PersistentDataType.STRING);
        Integer level = data.get(levelKey, PersistentDataType.INTEGER);
        String bonuses = data.get(bonusesKey, PersistentDataType.STRING);
        if (id == null || type == null || level == null || bonuses == null) return Optional.empty();

        try {
            GemData gemData = new GemData(GemType.valueOf(type), level);
            return Optional.of(new GemInstance(UUID.fromString(id), gemData, decodeBonuses(bonuses)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private String encodeBonuses(List<SecondaryBonus> bonuses) {
        return bonuses.stream().map(bonus -> {
            String attribute = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(bonus.attribute().getBytes(StandardCharsets.UTF_8));
            return attribute + "," + bonus.rarity().name() + "," + bonus.percentage();
        }).reduce((a, b) -> a + ";" + b).orElse("");
    }

    private List<SecondaryBonus> decodeBonuses(String encoded) {
        if (encoded.isEmpty()) return List.of();
        List<SecondaryBonus> bonuses = new ArrayList<>();
        for (String entry : encoded.split(";")) {
            String[] parts = entry.split(",", -1);
            if (parts.length != 3) throw new IllegalArgumentException("Bonificación inválida");
            String attribute = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            bonuses.add(new SecondaryBonus(attribute, BonusRarity.valueOf(parts[1]), Integer.parseInt(parts[2])));
        }
        return List.copyOf(bonuses);
    }

    private Material materialFor(GemType type) {
        return switch (type) {
            case BLOOD_RUBY -> Material.REDSTONE;
            case VITAL_EMERALD -> Material.EMERALD;
            case GLACIAL_SAPPHIRE -> Material.LAPIS_LAZULI;
            case ARCANE_AMETHYST -> Material.AMETHYST_SHARD;
            case SOLAR_TOPAZ -> Material.BLAZE_POWDER;
            case AQUAMARINE -> Material.PRISMARINE_CRYSTALS;
            case WILD_AMBER -> Material.HONEYCOMB;
            case ABYSSAL_ONYX -> Material.OBSIDIAN;
            case VOLTAIC_CITRINE -> Material.GLOWSTONE_DUST;
            case PRIMORDIAL_GEM -> Material.NETHER_STAR;
        };
    }
}
