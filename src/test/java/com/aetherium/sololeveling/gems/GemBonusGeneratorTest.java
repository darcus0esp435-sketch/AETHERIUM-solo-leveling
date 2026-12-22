package com.aetherium.sololeveling.gems;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GemBonusGeneratorTest {
    @Test
    void transcendentalGemRollsTwoBonusesIndependently() {
        GemBonusGenerator generator = new GemBonusGenerator();
        AtomicInteger rolls = new AtomicInteger();

        var bonuses = generator.generateForLevel(175, () -> {
            rolls.incrementAndGet();
            return new SecondaryBonus("Fuerza", BonusRarity.COMMON, 5);
        });

        assertEquals(2, bonuses.size());
        assertEquals(2, rolls.get());
    }

    @Test
    void absoluteAscensionGemRollsThreeBonusesIndependently() {
        GemBonusGenerator generator = new GemBonusGenerator();
        AtomicInteger rolls = new AtomicInteger();

        var bonuses = generator.generateForLevel(201, () -> {
            rolls.incrementAndGet();
            return new SecondaryBonus("Vitalidad", BonusRarity.DIVINE, 45);
        });

        assertEquals(3, bonuses.size());
        assertEquals(3, rolls.get());
    }
}
