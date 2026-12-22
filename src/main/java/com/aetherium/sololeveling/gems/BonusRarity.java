package com.aetherium.sololeveling.gems;

/** Rareza individual de una bonificación secundaria. */
public enum BonusRarity {
    COMMON("Normal", 5, 10),
    RARE("Rara", 11, 20),
    EPIC("Épica", 21, 30),
    LEGENDARY("Legendaria", 31, 40),
    DIVINE("Divina", 41, 50);

    private final String displayName;
    private final int minimumPercent;
    private final int maximumPercent;

    BonusRarity(String displayName, int minimumPercent, int maximumPercent) {
        this.displayName = displayName;
        this.minimumPercent = minimumPercent;
        this.maximumPercent = maximumPercent;
    }

    public String displayName() { return displayName; }
    public int minimumPercent() { return minimumPercent; }
    public int maximumPercent() { return maximumPercent; }
}
