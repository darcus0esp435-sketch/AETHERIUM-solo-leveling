package com.aetherium.sololeveling.listeners;
import com.aetherium.sololeveling.drops.GemDropService;import org.bukkit.entity.*;import org.bukkit.event.*;import org.bukkit.event.entity.EntityDeathEvent;
public final class GemDropListener implements Listener {private final GemDropService drops;public GemDropListener(GemDropService d){drops=d;}@EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void death(EntityDeathEvent e){LivingEntity m=e.getEntity();Player p=m.getKiller();if(p!=null)drops.tryDrop(p,m);}}
