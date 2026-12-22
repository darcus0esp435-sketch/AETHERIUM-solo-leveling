package com.aetherium.sololeveling.gems;

import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GemDropProfileRegistryTest {
    @Test
    void resolvesProfilesByMobSpeciesAndLevelRange() {
        GemDropProfileRegistry registry = new GemDropProfileRegistry();
        GemDropProfile low = new GemDropProfile(
                0.10, Map.of(GemType.BLOOD_RUBY, 1.0), Map.of(0, 1.0));
        GemDropProfile high = new GemDropProfile(
                0.25, Map.of(GemType.VITAL_EMERALD, 1.0), Map.of(0, 1.0));

        registry.register(EntityType.ZOMBIE, 1, 50, low, ignored -> List.of());
        registry.register(EntityType.ZOMBIE, 51, 100, high, ignored -> List.of());

        assertSame(low, registry.find(EntityType.ZOMBIE, 50).orElseThrow().profile());
        assertSame(high, registry.find(EntityType.ZOMBIE, 51).orElseThrow().profile());
        assertTrue(registry.find(EntityType.SKELETON, 51).isEmpty());
    }

    @Test
    void rejectsOverlappingProfilesForSameSpecies() {
        GemDropProfileRegistry registry = new GemDropProfileRegistry();
        GemDropProfile profile = new GemDropProfile(
                0.10, Map.of(GemType.BLOOD_RUBY, 1.0), Map.of(0, 1.0));
        registry.register(EntityType.ZOMBIE, 1, 50, profile, ignored -> List.of());

        assertThrows(IllegalArgumentException.class, () ->
                registry.register(EntityType.ZOMBIE, 50, 75, profile, ignored -> List.of()));
    }
}
