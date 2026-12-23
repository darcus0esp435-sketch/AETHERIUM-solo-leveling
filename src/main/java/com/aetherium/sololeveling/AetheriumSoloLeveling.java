package com.aetherium.sololeveling;

import com.aetherium.sololeveling.gems.GemAnnouncementService;
import com.aetherium.sololeveling.gems.GemBonusConfigLoader;
import com.aetherium.sololeveling.gems.GemBonusProfileRegistry;
import com.aetherium.sololeveling.gems.GemBonusRollService;
import com.aetherium.sololeveling.gems.GemFusionService;
import com.aetherium.sololeveling.gems.GemItemService;
import com.aetherium.sololeveling.gems.GemLoadoutService;
import com.aetherium.sololeveling.gems.GemAttributeService;
import com.aetherium.sololeveling.gems.GemAttributeListener;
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
    private GemAttributeService gemAttributeService;
    private GemDropService gemDropService;
    private MobLevelService mobLevelService;
    private GemDropRollService gemDropRollService;
    private GemDropProfileRegistry gemDropProfileRegistry;
    private GemBonusRollService gemBonusRollService;
    private GemBonusProfileRegistry gemBonusProfileRegistry;

    @Override
    public void onEnable() {
        instance = this;

        this.gemAnnouncementService = new GemAnnouncementService();
        this.gemFusionService = new GemFusionService(RandomGenerator.getDefault());
        this.gemItemService = new GemItemService(this);
        this.gemAttributeService = new GemAttributeService(this);
        this.gemLoadoutService = new GemLoadoutService(this, gemItemService, gemAttributeService);
        this.gemDropService = new GemDropService(gemItemService, gemAnnouncementService);
        this.mobLevelService = new MobLevelService(this);
        this.gemDropRollService = new GemDropRollService(RandomGenerator.getDefault());
        this.gemDropProfileRegistry = new GemDropProfileRegistry();
        this.gemBonusRollService = new GemBonusRollService(RandomGenerator.getDefault());
        this.gemBonusProfileRegistry = new GemBonusProfileRegistry();
        saveDefaultConfig();

        int loadedBonusProfiles = new GemBonusConfigLoader(this).loadInto(gemBonusProfileRegistry);
        int loadedDropProfiles = new GemDropConfigLoader(this).loadInto(
                gemDropProfileRegistry, gemBonusProfileRegistry, gemBonusRollService);
        getLogger().info("Tablas de bonificaciones cargadas: " + loadedBonusProfiles);
        getLogger().info("Perfiles de drops de gemas cargados: " + loadedDropProfiles);

        getServer().getPluginManager().registerEvents(
                new GemAttributeListener(this, gemLoadoutService, gemAttributeService), this);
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
        if (gemAttributeService != null) getServer().getOnlinePlayers().forEach(gemAttributeService::clear);
        gemAnnouncementService = null;
        gemFusionService = null;
        gemItemService = null;
        gemLoadoutService = null;
        gemAttributeService = null;
        gemDropService = null;
        mobLevelService = null;
        gemDropRollService = null;
        gemBonusRollService = null;
        if (gemDropProfileRegistry != null) gemDropProfileRegistry.clear();
        if (gemBonusProfileRegistry != null) gemBonusProfileRegistry.clear();
        gemDropProfileRegistry = null;
        gemBonusProfileRegistry = null;
        if (instance == this) instance = null;
    }

    public static AetheriumSoloLeveling getInstance() { return instance; }
    public GemAnnouncementService getGemAnnouncementService() { return gemAnnouncementService; }
    public GemFusionService getGemFusionService() { return gemFusionService; }
    public GemItemService getGemItemService() { return gemItemService; }
    public GemLoadoutService getGemLoadoutService() { return gemLoadoutService; }
    public GemAttributeService getGemAttributeService() { return gemAttributeService; }
    public GemDropService getGemDropService() { return gemDropService; }
    public MobLevelService getMobLevelService() { return mobLevelService; }
    public GemDropRollService getGemDropRollService() { return gemDropRollService; }
    public GemDropProfileRegistry getGemDropProfileRegistry() { return gemDropProfileRegistry; }
    public GemBonusRollService getGemBonusRollService() { return gemBonusRollService; }
    public GemBonusProfileRegistry getGemBonusProfileRegistry() { return gemBonusProfileRegistry; }
}
