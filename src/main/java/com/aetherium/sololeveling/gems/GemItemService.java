package com.aetherium.sololeveling.gems;
import com.aetherium.sololeveling.AetheriumSoloLeveling;
import net.kyori.adventure.text.Component;import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;import org.bukkit.NamespacedKey;import org.bukkit.inventory.ItemStack;import org.bukkit.inventory.meta.ItemMeta;import org.bukkit.persistence.PersistentDataType;import java.util.List;import java.util.Optional;
public final class GemItemService {
 private final NamespacedKey typeKey,levelKey,markerKey;
 public GemItemService(AetheriumSoloLeveling p){typeKey=new NamespacedKey(p,"gem_type");levelKey=new NamespacedKey(p,"gem_level");markerKey=new NamespacedKey(p,"aetherium_gem");}
 public ItemStack createGem(GemData g){ItemStack item=new ItemStack(Material.AMETHYST_SHARD);ItemMeta m=item.getItemMeta();m.displayName(Component.text(g.displayName(),NamedTextColor.LIGHT_PURPLE));m.lore(List.of(Component.text(g.type().primaryEffect(),NamedTextColor.GRAY),Component.text("Beneficio principal: +"+fmt(g.primaryBonusPercent())+"%",NamedTextColor.GREEN),Component.text("Objeto de AETHERIUM",NamedTextColor.DARK_PURPLE)));var p=m.getPersistentDataContainer();p.set(markerKey,PersistentDataType.BYTE,(byte)1);p.set(typeKey,PersistentDataType.STRING,g.type().name());p.set(levelKey,PersistentDataType.INTEGER,g.level());item.setItemMeta(m);return item;}
 public ItemStack createGemItem(GemType t,int l){return createGem(new GemData(t,l));}
 public Optional<GemData> readGem(ItemStack i){if(i==null||i.getType().isAir()||!i.hasItemMeta())return Optional.empty();var p=i.getItemMeta().getPersistentDataContainer();Byte mark=p.get(markerKey,PersistentDataType.BYTE);String type=p.get(typeKey,PersistentDataType.STRING);Integer level=p.get(levelKey,PersistentDataType.INTEGER);if(mark==null||mark!=(byte)1||type==null||level==null||level<1||level>50)return Optional.empty();try{return Optional.of(new GemData(GemType.valueOf(type),level));}catch(IllegalArgumentException e){return Optional.empty();}}
 private String fmt(double v){return v==Math.rint(v)?Long.toString((long)v):Double.toString(v).replace('.',',');}
}
