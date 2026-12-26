package com.aetherium.sololeveling.bridge;
import org.bukkit.Bukkit;import org.bukkit.entity.LivingEntity;import org.bukkit.plugin.Plugin;import java.lang.reflect.Method;import java.util.Optional;
public final class MobLevelsBridge {
 private Object api;private Method has,get,rank;private boolean present;
 public MobLevelsBridge(){Plugin p=Bukkit.getPluginManager().getPlugin("AETHERIUM-MOB-LEVELS");if(p==null||!p.isEnabled())return;try{Class<?> c=Class.forName("com.aetherium.moblevels.api.MobLevelAPI");Object a=null;try{a=c.getMethod("get").invoke(null);}catch(ReflectiveOperationException ignored){}if(a==null)a=p;has=c.getMethod("hasLevel",LivingEntity.class);get=c.getMethod("getLevel",LivingEntity.class);try{rank=c.getMethod("getRank",LivingEntity.class);}catch(NoSuchMethodException ignored){}api=a;present=true;}catch(Throwable ignored){present=false;}}
 public boolean isPresent(){return present;}public Optional<MobInfo> info(LivingEntity e){if(!present||api==null)return Optional.empty();try{if(!Boolean.TRUE.equals(has.invoke(api,e)))return Optional.empty();int n=Math.max(1,Math.min(10000,((Number)get.invoke(api,e)).intValue()));Object r=rank==null?null:rank.invoke(api,e);return Optional.of(new MobInfo(n,r==null?"NORMAL":r.toString()));}catch(Throwable ignored){return Optional.empty();}}
 public MobInfo infoOrDefault(LivingEntity e){return info(e).orElse(new MobInfo(1,"NORMAL"));}public record MobInfo(int level,String rank){}
}
