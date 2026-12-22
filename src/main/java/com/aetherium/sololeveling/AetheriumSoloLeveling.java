package com.aetherium.sololeveling;

import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumSoloLeveling extends JavaPlugin {

    private static AetheriumSoloLeveling instance;

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("AETHERIUM Solo Leveling iniciando...");
        getLogger().info("Motor de gemas preparado. Los sistemas se habilitarán por etapas.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM Solo Leveling detenido.");
        if (instance == this) {
            instance = null;
        }
    }

    public static AetheriumSoloLeveling getInstance() {
        return instance;
    }
}
