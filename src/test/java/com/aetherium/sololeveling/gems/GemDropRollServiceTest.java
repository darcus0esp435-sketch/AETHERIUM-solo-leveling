package com.aetherium.sololeveling.gems;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GemDropRollServiceTest {
    @Test
    void performsIndependentDropTypeAndLevelRolls() {
        Random sequence = new Random() {
            private final double[] values = {0.25, 0.75, 0.75};
            private int index;
            @Override public double nextDouble() { return values[index++]; }
        };
        GemDropProfile profile = new GemDropProfile(
                1.0,
                Map.of(GemType.BLOOD_RUBY, 1.0, GemType.VITAL_EMERALD, 1.0),
                Map.of(0, 1.0, 3, 1.0));

        GemInstance result = new GemDropRollService(sequence)
                .roll(50, profile, ignored -> List.of()).orElseThrow();

        assertEquals(GemType.VITAL_EMERALD, result.data().type());
        assertEquals(53, result.data().level());
    }

    @Test
    void canProduceNoDropWithoutInventingAChance() {
        GemDropProfile profile = new GemDropProfile(
                0.0, Map.of(GemType.BLOOD_RUBY, 1.0), Map.of(0, 1.0));
        assertTrue(new GemDropRollService(new Random(1))
                .roll(10, profile, ignored -> List.of()).isEmpty());
    }

    @Test
    void rejectsMoreThanThreeLevelsAboveMob() {
        assertThrows(IllegalArgumentException.class, () -> new GemDropProfile(
                0.5, Map.of(GemType.BLOOD_RUBY, 1.0), Map.of(4, 1.0)));
    }
}
