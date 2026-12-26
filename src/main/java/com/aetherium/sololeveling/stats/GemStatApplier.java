package com.aetherium.sololeveling.stats;
import com.aetherium.sololeveling.gems.*;import org.bukkit.attribute.*;import org.bukkit.entity.Player;import java.nio.charset.StandardCharsets;import java.util.UUID;
public final class GemStatApplier {
 public void apply(Player p,GemLoadout l){clear(p);for(int i=0;i<5;i++){GemData g=l.getSlot(i);if(g!=null)one(p,g.type(),g.level()*.005D,i);}}
 private void one(Player p,GemType t,double pct,int slot){UUID id=UUID.nameUUIDFromBytes(("aetherium-gem-"+slot+"-"+t.name()).getBytes(StandardCharsets.UTF_8));switch(t){
 case BLOOD_RUBY->mod(p,Attribute.ATTACK_DAMAGE,id,pct,AttributeModifier.Operation.ADD_SCALAR);
 case VITAL_EMERALD->mod(p,Attribute.MAX_HEALTH,id,pct,AttributeModifier.Operation.ADD_SCALAR);
 case GLACIAL_SAPPHIRE->mod(p,Attribute.ARMOR,id,pct*2,AttributeModifier.Operation.ADD_NUMBER);
 case AQUAMARINE->mod(p,Attribute.MOVEMENT_SPEED,id,pct,AttributeModifier.Operation.ADD_SCALAR);
 case WILD_AMBER->mod(p,Attribute.JUMP_STRENGTH,id,pct,AttributeModifier.Operation.ADD_SCALAR);
 case VOLTAIC_CITRINE->mod(p,Attribute.ATTACK_SPEED,id,pct,AttributeModifier.Operation.ADD_SCALAR);
 default->{}
 }}
 private void mod(Player p,Attribute a,UUID id,double amount,AttributeModifier.Operation op){AttributeInstance x=p.getAttribute(a);if(x==null)return;x.getModifiers().stream().filter(m->m.getUniqueId().equals(id)).toList().forEach(x::removeModifier);x.addModifier(new AttributeModifier(id,"aetherium_gem",amount,op));}
 public void clear(Player p){for(Attribute a:Attribute.values()){AttributeInstance x=p.getAttribute(a);if(x!=null)x.getModifiers().stream().filter(m->m.getName().startsWith("aetherium_gem")).toList().forEach(x::removeModifier);}}
}
