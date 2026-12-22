# AETHERIUM — Solo Leveling

Plugin de Minecraft para Paper 1.21, desarrollado desde una base nueva. El proyecto utiliza Java 21 y Gradle.

## Estado del proyecto

- Plataforma: Paper API 1.21.
- Lenguaje: Java 21.
- Build: Gradle.
- Clase principal: `com.aetherium.sololeveling.AetheriumSoloLeveling`.
- Desarrollo actual: núcleo de gemas, cinco ranuras persistentes, comandos, fusión y publicación de drops en el mundo.

## Sistemas planificados

- Diez tipos iniciales de gemas para beneficios del jugador.
- Cinco ranuras de gemas, sin repetir tipo.
- Cinco etapas de progresión: Tradicional, Avanzada, MASTER, Trascendental y Ascensión Absoluta.
- Bonificaciones secundarias independientes con rarezas Normal, Rara, Épica, Legendaria y Divina.
- Servicio de publicación de drops sin propietario ni protección de recogida; cualquier jugador puede recogerlos.
- Avisos mundiales de hallazgos extraordinarios y anuncios especiales al recoger gemas excepcionales.
- Fusión de cinco gemas, catalizador VIP y conservación de la gema de menor nivel en caso de fallo.
- Persistencia de objetos y desbloqueos, protección contra duplicación y validación del lado servidor.

## Reglas aprobadas y pendientes

La especificación detallada está en [docs/SISTEMA-DE-GEMAS.md](docs/SISTEMA-DE-GEMAS.md). Los porcentajes de drop, probabilidades de rareza, balance de atributos y tasas de éxito que aún no fueron definidos deben permanecer configurables o pendientes; no se inventarán como reglas definitivas.

## Integración de drops

El plugin expone `AetheriumSoloLeveling#getGemDropService()`. El sistema que gestione los niveles reales de los mobs debe invocar:

```java
plugin.getGemDropService().drop(location, mobLevel, gemInstance);
```

El servicio recibe el nivel real del mob y la gema ya generada. No calcula probabilidades ni inventa niveles: la tirada de drop, el tipo y el nivel de la gema deben proceder del sistema de progresión que los controle. Si la gema supera el nivel del mob, publica el anuncio mundial **HALLAZGO EXTRAORDINARIO**. El objeto queda en el suelo sin propietario, con recogida inmediata y sin prioridad para quien mató al mob.

Los anuncios de gemas legendarias/divinas se disparan cuando un jugador recoge la gema, no al generarla. La integración automática con muertes de mobs queda pendiente hasta conectar la fuente real de niveles de AETHERIUM.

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
