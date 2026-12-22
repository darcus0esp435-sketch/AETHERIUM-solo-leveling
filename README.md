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

Los anuncios de gemas legendarias/divinas se disparan cuando un jugador recoge la gema, no al generarla. La muerte de mobs ya está conectada: solo genera gemas si la entidad tiene un nivel guardado y existe un perfil para su especie y tramo. Los perfiles se cargan desde `src/main/resources/config.yml` al iniciar el plugin.

## Integración de niveles de mobs

Los mobs iniciales contemplados son los mobs vanilla de Minecraft. El plugin no asigna niveles arbitrarios por especie: el sistema que cree o escale cada mob debe establecer su nivel real mediante la API:

```java
AetheriumSoloLeveling plugin = AetheriumSoloLeveling.getInstance();
plugin.getMobLevelService().setLevel(mob, 25);
```

El nivel se guarda en el `PersistentDataContainer` de la entidad y sobrevive a reinicios mientras la entidad conserve sus datos. Para consultar el nivel:

```java
var level = plugin.getMobLevelService().getLevel(mob);
if (level.isPresent()) {
    int mobLevel = level.getAsInt();
    // El sistema de recompensas puede decidir sus tiradas con este nivel.
}
```

Si una entidad no tiene nivel asignado, se considera **sin nivel conocido** y no debe generar drops de gemas por una suposición. Cuando el sistema de mobs confirme las tres tiradas (si cae, tipo y nivel de gema), puede publicar el objeto con:

```java
plugin.getGemDropService().drop(mob.getLocation(), mobLevel, gemInstance);
```

La gema no puede superar al mob por más de tres niveles. Las probabilidades de drop, distribución de tipos y distribución de niveles siguen pendientes de balance y no se activan con porcentajes inventados.

El motor de tiradas está disponible para el sistema de mobs mediante `getGemDropRollService().roll(mobLevel, profile, bonusFactory)`. Cada `GemDropProfile` exige que se definan expresamente la probabilidad de caída, los pesos de los diez tipos y los pesos de los desplazamientos de nivel. No incluye una tabla predeterminada. El perfil permite que los mobs de nivel superior tengan una probabilidad de drop mayor, configurando perfiles adecuados por nivel o especie. La fábrica de bonificaciones también se inyecta, para no inventar atributos ni rarezas.

La muerte de mobs ya está conectada al motor. Cuando el sistema de niveles asigna el nivel a una entidad y existe un perfil registrado para su especie y tramo, el listener ejecuta automáticamente las tres tiradas y publica la gema como drop adicional (sin reemplazar el botín vanilla). Ejemplo de integración:

```java
plugin.getMobLevelService().setLevel(zombie, mobLevel);

GemDropProfile profile = new GemDropProfile(
    configuredDropChance,
    configuredGemTypeWeights,
    configuredGemLevelOffsetWeights
);

plugin.getGemDropProfileRegistry().register(
    EntityType.ZOMBIE,
    minimumLevel,
    maximumLevel,
    profile,
    bonusFactory
);
```

El ejemplo usa valores suministrados por la configuración del servidor; no fija porcentajes ni tablas de tipos. Se pueden registrar perfiles separados por especie y tramo de nivel. Si falta nivel o perfil, no se genera un drop de gema. Los cambios de `config.yml` requieren reiniciar el servidor para volver a cargar los perfiles.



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
