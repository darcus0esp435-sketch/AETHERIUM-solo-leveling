package com.aetherium.sololeveling.gems;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.*;

class GemFusionServiceTest {
    private GemInstance gem(int level, GemType type) {
        return new GemInstance(UUID.randomUUID(), new GemData(type, level), List.of());
    }

    @Test
    void failedFusionConsumesFourAndReturnsTheLowestGem() {
        List<GemInstance> materials = List.of(
                gem(8, GemType.BLOOD_RUBY), gem(8, GemType.BLOOD_RUBY),
                gem(8, GemType.BLOOD_RUBY), gem(8, GemType.BLOOD_RUBY),
                gem(8, GemType.BLOOD_RUBY));
        GemInstance expectedReturned = materials.stream()
                .min(java.util.Comparator.comparing(g -> g.id().toString())).orElseThrow();
        GemFusionService service = new GemFusionService(RandomGenerator.getDefault());

        FusionOutcome result = service.fuse(materials, 0.0, false,
                input -> gem(10, GemType.BLOOD_RUBY));

        assertFalse(result.successful());
        assertEquals(4, result.consumed().size());
        assertEquals(expectedReturned, result.returnedGem().orElseThrow());
        assertEquals("LA MISERICORDIA DE LOS DIOSES", result.announcementTitle());
    }

    @Test
    void successfulFusionConsumesFiveAndCreatesHigherGem() {
        List<GemInstance> materials = List.of(
                gem(1, GemType.BLOOD_RUBY), gem(1, GemType.BLOOD_RUBY),
                gem(1, GemType.BLOOD_RUBY), gem(1, GemType.BLOOD_RUBY),
                gem(1, GemType.BLOOD_RUBY));
        GemFusionService service = new GemFusionService(RandomGenerator.getDefault());

        FusionOutcome result = service.fuse(materials, 1.0, true,
                input -> gem(2, GemType.BLOOD_RUBY));

        assertTrue(result.successful());
        assertEquals(5, result.consumed().size());
        assertEquals(2, result.createdGem().orElseThrow().data().level());
        assertTrue(result.vipCatalystConsumed());
    }

    @Test
    void traditionalFusionRejectsDifferentGemTypes() {
        List<GemInstance> materials = List.of(
                gem(49, GemType.BLOOD_RUBY), gem(49, GemType.BLOOD_RUBY),
                gem(49, GemType.VITAL_EMERALD), gem(49, GemType.BLOOD_RUBY),
                gem(49, GemType.BLOOD_RUBY));
        GemFusionService service = new GemFusionService(RandomGenerator.getDefault());

        assertThrows(IllegalArgumentException.class, () ->
                service.fuse(materials, 1.0, false, input -> gem(50, GemType.BLOOD_RUBY)));
    }
}
