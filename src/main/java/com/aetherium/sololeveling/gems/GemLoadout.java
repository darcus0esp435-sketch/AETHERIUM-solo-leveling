package com.aetherium.sololeveling.gems;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * In-memory validation model for the five equipped gem slots.
 * Player persistence and inventory UI will be connected in a later module.
 */
public final class GemLoadout {
    public static final int SLOT_COUNT = 5;

    private final GemData[] slots = new GemData[SLOT_COUNT];

    public boolean equip(int slot, GemData gem) {
        if (slot < 0 || slot >= SLOT_COUNT || gem == null) {
            return false;
        }

        for (int index = 0; index < SLOT_COUNT; index++) {
            if (index != slot && slots[index] != null && slots[index].type() == gem.type()) {
                return false;
            }
        }

        slots[slot] = gem;
        return true;
    }

    public Optional<GemData> remove(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return Optional.empty();
        }
        GemData previous = slots[slot];
        slots[slot] = null;
        return Optional.ofNullable(previous);
    }

    public Optional<GemData> get(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return Optional.empty();
        }
        return Optional.ofNullable(slots[slot]);
    }

    public List<GemData> equippedGems() {
        return Collections.unmodifiableList(
                Arrays.stream(slots).filter(gem -> gem != null).toList()
        );
    }

    public boolean hasDuplicateTypes() {
        EnumSet<GemType> seen = EnumSet.noneOf(GemType.class);
        for (GemData gem : slots) {
            if (gem != null && !seen.add(gem.type())) {
                return true;
            }
        }
        return false;
    }
}
