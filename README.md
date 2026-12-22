# AETHERIUM — Solo Leveling

Plugin de Minecraft para Paper 1.21, desarrollado desde una base nueva. El proyecto utiliza Java 21 y Gradle.

## Estado del proyecto

- Plataforma: Paper API 1.21.
- Lenguaje: Java 21.
- Build: Gradle.
- Clase principal: `com.aetherium.sololeveling.AetheriumSoloLeveling`.
- Desarrollo actual: núcleo del sistema de gemas, bonificaciones, anuncios y fusión.

## Sistemas planificados

- Diez tipos iniciales de gemas para beneficios del jugador.
- Cinco ranuras de gemas, sin repetir tipo.
- Cinco etapas de progresión: Tradicional, Avanzada, MASTER, Trascendental y Ascensión Absoluta.
- Bonificaciones secundarias independientes con rarezas Normal, Rara, Épica, Legendaria y Divina.
- Drops independientes por mob y avisos mundiales de hallazgos extraordinarios.
- Fusión de cinco gemas, catalizador VIP y conservación de la gema de menor nivel en caso de fallo.
- Persistencia de objetos y desbloqueos, protección contra duplicación y validación del lado servidor.

## Reglas aprobadas y pendientes

La especificación detallada está en [docs/SISTEMA-DE-GEMAS.md](docs/SISTEMA-DE-GEMAS.md). Los porcentajes de drop, probabilidades de rareza, balance de atributos y tasas de éxito que aún no fueron definidos deben permanecer configurables o pendientes; no se inventarán como reglas definitivas.

## Compilar

Se requiere JDK 21 y Gradle instalado:

```bash
gradle clean build
```

El JAR se genera en `build/libs/`.

## Estructura

```
src/main/java/com/aetherium/sololeveling/
  AetheriumSoloLeveling.java
  gems/
    GemData.java
    GemType.java
    ...
src/main/resources/
  plugin.yml
docs/
  SISTEMA-DE-GEMAS.md
```

## Principios técnicos

1. La lógica que afecta inventarios, drops y fusiones debe validarse en el servidor.
2. Los objetos de gema deben identificarse con metadatos persistentes, no solo por su nombre o lore.
3. Las operaciones de fusión deben ser atómicas: validar primero, consumir después.
4. No declarar una compilación correcta sin ejecutar y verificar el build.
