package com.aetherium.sololeveling;

import com.aetherium.sololeveling.gems.GemItemService;
import com.aetherium.sololeveling.integration.MobLevelsBridge;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumSoloLeveling extends JavaPlugin {

    private static AetheriumSoloLeveling instance;
    private GemItemService gemItemService;

    @Override
    public void onEnable() {
        instance = this;
        gemItemService = new GemItemService(this);
        new MobLevelsBridge(this).register();
        getLogger().info("AETHERIUM Solo Leveling iniciado.");
        getLogger().info("Registro de gemas y servicio de objetos preparados.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM Solo Leveling detenido.");
        gemItemService = null;
        if (instance == this) {
            instance = null;
        }
    }

    public static AetheriumSoloLeveling getInstance() {
        return instance;
    }

    public GemItemService getGemItemService() {
        return gemItemService;
    }
}
