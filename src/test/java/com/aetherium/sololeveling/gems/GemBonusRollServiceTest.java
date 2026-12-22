package com.aetherium.sololeveling.gems;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GemBonusRollServiceTest {
    @Test
    void rollsConfiguredAttributesRaritiesAndPercentagesIndependently() {
        GemBonusProfile profile = new GemBonusProfile(
                Map.of("Fuerza", 1.0, "Vitalidad", 1.0),
                Map.of(BonusRarity.COMMON, 1.0, BonusRarity.LEGENDARY, 1.0),
                Map.of(
                        BonusRarity.COMMON, new GemBonusProfile.PercentRange(2, 8),
                        BonusRarity.LEGENDARY, new GemBonusProfile.PercentRange(31, 40)));
        GemBonusRollService service = new GemBonusRollService(new Random(1234));

        SecondaryBonus first = service.roll(profile);
        SecondaryBonus second = service.roll(profile);

        assertTrue(java.util.List.of("Fuerza", "Vitalidad").contains(first.attribute()));
        assertTrue(java.util.List.of("Fuerza", "Vitalidad").contains(second.attribute()));
        assertConfiguredRange(first);
        assertConfiguredRange(second);
    }

    @Test
    void stageFourAndFiveGenerateTwoAndThreeIndependentBonuses() {
        GemBonusProfile profile = new GemBonusProfile(
                Map.of("Fuerza", 1.0),
                Map.of(BonusRarity.LEGENDARY, 1.0),
                Map.of(BonusRarity.LEGENDARY, new GemBonusProfile.PercentRange(31, 40)));
        GemBonusProfileRegistry registry = new GemBonusProfileRegistry();
        registry.register(151, 200, profile);
        registry.register(201, 300, profile);
        GemBonusRollService service = new GemBonusRollService(new Random(99));

        assertEquals(2, service.generateForLevel(175, registry).size());
        assertEquals(3, service.generateForLevel(201, registry).size());
        assertEquals(0, service.generateForLevel(100, registry).size());
    }

    @Test
    void missingProfileForAdvancedGemFailsInsteadOfInventingBonuses() {
        GemBonusRollService service = new GemBonusRollService(new Random(1));
        assertThrows(IllegalStateException.class,
                () -> service.generateForLevel(101, new GemBonusProfileRegistry()));
    }

    private static void assertConfiguredRange(SecondaryBonus bonus) {
        if (bonus.rarity() == BonusRarity.COMMON) {
            assertTrue(bonus.percentage() >= 2 && bonus.percentage() <= 8);
        } else {
            assertEquals(BonusRarity.LEGENDARY, bonus.rarity());
            assertTrue(bonus.percentage() >= 31 && bonus.percentage() <= 40);
        }
    }
}
