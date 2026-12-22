package com.aetherium.sololeveling;

import com.aetherium.sololeveling.gems.GemAnnouncementService;
import com.aetherium.sololeveling.gems.GemFusionService;
import com.aetherium.sololeveling.gems.GemItemService;
import com.aetherium.sololeveling.gems.GemLoadoutService;
import com.aetherium.sololeveling.gems.GemCommand;
import com.aetherium.sololeveling.gems.GemDropService;
import com.aetherium.sololeveling.gems.GemDropRollService;
import com.aetherium.sololeveling.gems.GemDropProfileRegistry;
import com.aetherium.sololeveling.gems.GemDropConfigLoader;
import com.aetherium.sololeveling.gems.GemMobDeathListener;
import com.aetherium.sololeveling.gems.GemPickupListener;
import com.aetherium.sololeveling.gems.MobLevelService;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.random.RandomGenerator;

public final class AetheriumSoloLeveling extends JavaPlugin {

    private static AetheriumSoloLeveling instance;
    private GemAnnouncementService gemAnnouncementService;
    private GemFusionService gemFusionService;
    private GemItemService gemItemService;
    private GemLoadoutService gemLoadoutService;
    private GemDropService gemDropService;
    private MobLevelService mobLevelService;
    private GemDropRollService gemDropRollService;
    private GemDropProfileRegistry gemDropProfileRegistry;

    @Override
    public void onEnable() {
        instance = this;

        this.gemAnnouncementService = new GemAnnouncementService();
        this.gemFusionService = new GemFusionService(RandomGenerator.getDefault());
        this.gemItemService = new GemItemService(this);
        this.gemLoadoutService = new GemLoadoutService(this, gemItemService);
        this.gemDropService = new GemDropService(gemItemService, gemAnnouncementService);
        this.mobLevelService = new MobLevelService(this);
        this.gemDropRollService = new GemDropRollService(RandomGenerator.getDefault());
        this.gemDropProfileRegistry = new GemDropProfileRegistry();
        saveDefaultConfig();
        int loadedDropProfiles = new GemDropConfigLoader(this).loadInto(gemDropProfileRegistry);
        getLogger().info("Perfiles de drops de gemas cargados: " + loadedDropProfiles);
        getServer().getPluginManager().registerEvents(new GemMobDeathListener(
                mobLevelService, gemDropProfileRegistry, gemDropRollService, gemDropService), this);
        getServer().getPluginManager().registerEvents(
                new GemPickupListener(gemItemService, gemAnnouncementService), this);

        GemCommand gemCommand = new GemCommand(gemLoadoutService);
        if (getCommand("gemas") != null) {
            getCommand("gemas").setExecutor(gemCommand);
            getCommand("gemas").setTabCompleter(gemCommand);
        } else {
            getLogger().severe("El comando gemas no está declarado en plugin.yml");
        }

        getLogger().info("AETHERIUM Solo Leveling iniciado.");
        getLogger().info("Servicios del sistema de gemas cargados.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AETHERIUM Solo Leveling detenido.");
        gemAnnouncementService = null;
        gemFusionService = null;
        gemItemService = null;
        gemLoadoutService = null;
        gemDropService = null;
        mobLevelService = null;
        gemDropRollService = null;
        if (gemDropProfileRegistry != null) gemDropProfileRegistry.clear();
        gemDropProfileRegistry = null;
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

    public GemLoadoutService getGemLoadoutService() {
        return gemLoadoutService;
    }

    public GemDropService getGemDropService() {
        return gemDropService;
    }

    public MobLevelService getMobLevelService() {
        return mobLevelService;
    }

    public GemDropRollService getGemDropRollService() {
        return gemDropRollService;
    }

    public GemDropProfileRegistry getGemDropProfileRegistry() {
        return gemDropProfileRegistry;
    }
}
