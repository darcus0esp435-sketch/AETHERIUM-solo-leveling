package com.aetherium.sololeveling.gems;

/**
 * Colección inicial de gemas dedicadas a beneficios del jugador.
 * Los porcentajes efectivos se calcularán en servicios separados para
 * poder aplicar límites específicos por atributo.
 */
public enum GemType {
    BLOOD_RUBY("Rubí de Sangre", "Daño físico y mágico"),
    VITAL_EMERALD("Esmeralda Vital", "Vida máxima"),
    GLACIAL_SAPPHIRE("Zafiro Glacial", "Resistencia física"),
    ARCANE_AMETHYST("Amatista Arcana", "Poder mágico y maná"),
    SOLAR_TOPAZ("Topacio Solar", "Resistencia al fuego"),
    AQUAMARINE("Aguamarina", "Velocidad de movimiento"),
    WILD_AMBER("Ámbar Salvaje", "Altura de salto"),
    ABYSSAL_ONYX("Ónix Abisal", "Visión nocturna"),
    VOLTAIC_CITRINE("Citrino Voltáico", "Velocidad de ataque"),
    PRIMORDIAL_GEM("Gema Primordial", "Regeneración de vida y maná");

    private final String displayName;
    private final String primaryEffect;

    GemType(String displayName, String primaryEffect) {
        this.displayName = displayName;
        this.primaryEffect = primaryEffect;
    }

    public String displayName() {
        return displayName;
    }

    public String primaryEffect() {
        return primaryEffect;
    }
}
