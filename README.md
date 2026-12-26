# AETHERIUM Solo Leveling

Plugin independiente para Paper 1.21.4 / Java 21.

## Versión 0.2.1 — integración de sistemas

- Diez tipos de gemas con identidad persistente mediante PersistentDataContainer.
- Drops configurables al derrotar criaturas; integración reflectiva opcional con AETHERIUM-MOB-LEVELS y fallback seguro a nivel 1.
- Cinco ranuras de equipamiento por jugador, sin repetir tipo de gema.
- Persistencia de ranuras por UUID en `loadouts.yml` y restauración de atributos al reconectar.
- Comando `/gem list|equip|unequip|info`.
- Comando `/fuse`: cinco gemas del mismo tipo y nivel producen una del nivel siguiente; consume cantidades incluso si están apiladas.
- Al crear la primera gema de nivel 50 se guarda el desbloqueo permanente de etapa 2 en `stages.yml`.

## Atributos aplicados

La bonificación base es nivel × 0,50%. Esta versión aplica directamente daño, vida máxima, armadura, velocidad de movimiento, salto y velocidad de ataque. Los efectos de maná, resistencia al fuego, visión nocturna y regeneración quedan reservados para sus sistemas específicos; no se simulan con atributos incorrectos.

## Configuración

Los porcentajes y multiplicadores de drops se configuran en `plugins/AETHERIUM-SoloLeveling/config.yml`. La dependencia MOB-LEVELS es opcional (`softdepend`).

## Compilar

Requiere JDK 21 y Gradle 8.10.2 o compatible:

```bash
gradle clean build
```

El JAR se genera en `build/libs/`.
