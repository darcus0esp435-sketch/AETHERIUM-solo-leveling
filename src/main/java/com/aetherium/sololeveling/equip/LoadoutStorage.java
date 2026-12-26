package com.aetherium.sololeveling.equip;
import com.aetherium.sololeveling.gems.*;import org.bukkit.configuration.file.*;import org.bukkit.plugin.java.JavaPlugin;import java.io.*;import java.util.*;import java.util.concurrent.ConcurrentHashMap;
public final class LoadoutStorage {
 private final JavaPlugin plugin;private final File file;private final FileConfiguration yaml;private final Map<UUID,GemLoadout> cache=new ConcurrentHashMap<>();
 public LoadoutStorage(JavaPlugin p){plugin=p;file=new File(p.getDataFolder(),"loadouts.yml");p.getDataFolder().mkdirs();yaml=YamlConfiguration.loadConfiguration(file);}
 public GemLoadout get(UUID id){return cache.computeIfAbsent(id,this::load);}
 private GemLoadout load(UUID id){GemLoadout l=new GemLoadout();String p=id.toString();for(int i=0;i<5;i++){String t=yaml.getString(p+"."+i+".type");int n=yaml.getInt(p+"."+i+".level",1);if(t!=null)try{l.setSlot(i,new GemData(GemType.valueOf(t),n));}catch(IllegalArgumentException ignored){}}return l;}
 public synchronized void save(UUID id,GemLoadout l){cache.put(id,l);String p=id.toString();yaml.set(p,null);for(int i=0;i<5;i++){GemData g=l.getSlot(i);if(g!=null){yaml.set(p+"."+i+".type",g.type().name());yaml.set(p+"."+i+".level",g.level());}}persist();}
 public synchronized void saveAll(){for(var e:cache.entrySet()){String p=e.getKey().toString();yaml.set(p,null);for(int i=0;i<5;i++){GemData g=e.getValue().getSlot(i);if(g!=null){yaml.set(p+"."+i+".type",g.type().name());yaml.set(p+"."+i+".level",g.level());}}}persist();}
 private void persist(){try{yaml.save(file);}catch(IOException e){plugin.getLogger().warning("No se pudo guardar loadouts: "+e.getMessage());}}
}
