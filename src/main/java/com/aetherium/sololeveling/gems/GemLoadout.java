package com.aetherium.sololeveling.gems;
import java.util.*;
public final class GemLoadout {
 public static final int SLOT_COUNT=5;private final GemData[] slots=new GemData[SLOT_COUNT];
 public boolean equip(int s,GemData g){if(!valid(s)||g==null||!canEquip(g.type()))return false;slots[s]=g;return true;}
 public Optional<GemData> remove(int s){if(!valid(s))return Optional.empty();GemData g=slots[s];slots[s]=null;return Optional.ofNullable(g);}
 public Optional<GemData> get(int s){return valid(s)?Optional.ofNullable(slots[s]):Optional.empty();}
 public GemData getSlot(int s){return valid(s)?slots[s]:null;}public void setSlot(int s,GemData g){if(valid(s))slots[s]=g;}
 public boolean canEquip(GemType t){if(t==null||firstEmptySlot()<0)return false;for(GemData g:slots)if(g!=null&&g.type()==t)return false;return true;}
 public int firstEmptySlot(){for(int i=0;i<SLOT_COUNT;i++)if(slots[i]==null)return i;return -1;}
 public List<GemData> equippedGems(){return Arrays.stream(slots).filter(Objects::nonNull).toList();}
 public boolean hasDuplicateTypes(){Set<GemType>s=EnumSet.noneOf(GemType.class);for(GemData g:slots)if(g!=null&&!s.add(g.type()))return true;return false;}
 private boolean valid(int s){return s>=0&&s<SLOT_COUNT;}
}
