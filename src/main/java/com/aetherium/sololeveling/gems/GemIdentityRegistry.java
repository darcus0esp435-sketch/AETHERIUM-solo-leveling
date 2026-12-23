package com.aetherium.sololeveling.gems;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * Persistent first-owner registry for gem UUIDs. It prevents a copied gem
 * identity from being accepted by a different player after reconnects/restarts.
 * Dropping a gem releases the owner so normal world trading remains possible.
 */
public final class GemIdentityRegistry {
    private final JavaPlugin plugin;
    private final File file;
    private final YamlConfiguration data;

    public GemIdentityRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "gem-identities.yml");
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            throw new IllegalStateException("No se pudo crear la carpeta de datos del plugin");
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public synchronized boolean claim(UUID gemId, UUID ownerId) {
        String path = "owners." + gemId;
        String existing = data.getString(path);
        if (existing != null) {
            try {
                return UUID.fromString(existing).equals(ownerId);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Identidad de gema corrupta " + gemId + "; se rechaza por seguridad.");
                return false;
            }
        }
        data.set(path, ownerId.toString());
        save();
        return true;
    }

    public synchronized void release(UUID gemId, UUID ownerId) {
        String path = "owners." + gemId;
        String existing = data.getString(path);
        if (existing == null) return;
        try {
            if (UUID.fromString(existing).equals(ownerId)) {
                data.set(path, null);
                save();
            }
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("No se pudo liberar la identidad corrupta de gema " + gemId);
        }
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar el registro global de identidades de gemas", ex);
        }
    }
}
