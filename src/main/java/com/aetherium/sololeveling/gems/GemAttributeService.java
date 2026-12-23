package com.aetherium.sololeveling.gems;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Applies the configured primary and secondary gem bonuses as player attributes.
 * No balance is enabled implicitly: an effect needs an attribute mapping and a
 * positive per-attribute cap in config.yml.
 */
public final class GemAttributeService {
    private final JavaPlugin plugin;

    public GemAttributeService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void refresh(Player player, List<GemInstance> equipped) {
        Map<String, Attribute> configured = configuredAttributes();
        for (Attribute attribute : new HashSet<>(configured.values())) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifierKey(attribute));
            }
        }

        Map<Attribute, Double> totals = new HashMap<>();
        for (GemInstance gem : equipped) {
            String primaryPath = "gem-effects.primary." + gem.data().type().name();
            String primaryAttribute = plugin.getConfig().getString(primaryPath);
            if (primaryAttribute != null) {
                addContribution(totals, primaryAttribute, gem.data().primaryBonusPercent());
            }

            for (SecondaryBonus bonus : gem.secondaryBonuses()) {
                String secondaryAttribute = plugin.getConfig().getString(
                        "gem-effects.secondary." + bonus.attribute());
                if (secondaryAttribute != null) {
                    addContribution(totals, secondaryAttribute, bonus.percentage());
                }
            }
        }

        for (Map.Entry<Attribute, Double> entry : totals.entrySet()) {
            Attribute attribute = entry.getKey();
            String configName = attribute.getKey().getKey().toUpperCase(Locale.ROOT);
            double cap = plugin.getConfig().getDouble("gem-effects.caps." + configName, 0.0D);
            if (!Double.isFinite(cap) || cap <= 0.0D) continue;

            double percentage = Math.min(entry.getValue(), cap);
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null || percentage <= 0.0D) continue;

            instance.addModifier(new AttributeModifier(
                    modifierKey(attribute),
                    percentage / 100.0D,
                    AttributeModifier.Operation.ADD_SCALAR));
        }
    }

    public void clear(Player player) {
        for (Attribute attribute : configuredAttributes().values()) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) instance.removeModifier(modifierKey(attribute));
        }
    }

    private void addContribution(Map<Attribute, Double> totals, String rawAttribute, double percentage) {
        if (!Double.isFinite(percentage) || percentage <= 0.0D) return;
        Attribute attribute = resolve(rawAttribute);
        if (attribute != null) totals.merge(attribute, percentage, Double::sum);
    }

    private Map<String, Attribute> configuredAttributes() {
        Map<String, Attribute> attributes = new HashMap<>();
        for (String path : List.of("gem-effects.primary", "gem-effects.secondary")) {
            var section = plugin.getConfig().getConfigurationSection(path);
            if (section == null) continue;
            for (String key : section.getKeys(false)) {
                String raw = section.getString(key);
                if (raw == null) continue;
                Attribute attribute = resolve(raw);
                if (attribute != null) attributes.put(raw, attribute);
            }
        }
        return attributes;
    }

    private Attribute resolve(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            String key = raw.toLowerCase(Locale.ROOT);
            return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key));
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Atributo de gema inválido: " + raw);
            return null;
        }
    }

    private NamespacedKey modifierKey(Attribute attribute) {
        return new NamespacedKey(plugin, "gem_" + attribute.getKey().getKey());
    }
}
