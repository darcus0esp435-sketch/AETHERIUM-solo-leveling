package com.aetherium.sololeveling;

import com.aetherium.sololeveling.gems.GemAnnouncementService;
import com.aetherium.sololeveling.gems.GemFusionService;
import com.aetherium.sololeveling.gems.GemItemService;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.random.RandomGenerator;

public final class AetheriumSoloLeveling extends JavaPlugin {

    private static AetheriumSoloLeveling instance;
    private GemAnnouncementService gemAnnouncementService;
    private GemFusionService gemFusionService;
    private GemItemService gemItemService;

    @Override
    public void onEnable() {
        instance = this;

        this.gemAnnouncementService = new GemAnnouncementService();
        this.gemFusionService = new GemFusionService(RandomGenerator.getDefault());
        this.gemItemService = new GemItemService(this);

        getLogger().info("AETHERIUM Solo Leveling iniciado.");
        getLogger().info("Servicios del sistema de gemas cargados.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM Solo Leveling detenido.");
        gemAnnouncementService = null;
        gemFusionService = null;
        gemItemService = null;
        if (instance == this) {
            instance = null;
        }
    }

    public static AetheriumSoloLeveling getInstance() {
        return instance;
    }

    public GemAnnouncementService getGemAnnouncementService() {
        return gemAnnouncementService;
    }

    public GemFusionService getGemFusionService() {
        return gemFusionService;
    }

    public GemItemService getGemItemService() {
        return gemItemService;
    }
}
