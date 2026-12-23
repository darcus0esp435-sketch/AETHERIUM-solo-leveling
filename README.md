# AETHERIUM — Solo Leveling

Plugin Paper 1.21.4, Java 21 y Gradle.

## Estado del proyecto

- Versión de desarrollo: **0.4.0**.
- Motor de atributos configurable para las cinco ranuras.
- Registro persistente de propietario por UUID de gema, control de copias al entrar y recoger objetos.
- Fusión conectada al inventario real mediante `/gemas fusionar`.
- La fusión usa cinco gemas de un mismo nivel; niveles 1–49 requieren el mismo tipo y desde nivel 50 se pondera el tipo resultante por la cantidad de cada material.
- En éxito se consumen cinco y se entrega la gema de nivel siguiente. En fallo se consumen cuatro y queda una de las cinco.

## Cómo fusionar

1. Lleva cinco gemas compatibles en tu inventario normal (cada una debe ser un objeto individual).
2. Ejecuta `/gemas fusionar`.
3. El plugin valida nivel, tipo, identidad y tasa configurada antes de consumir materiales.

La tasa aprobada para cinco gemas nivel 1 que producen una gema nivel 2 es 100%. Otras tasas no están definidas y permanecen desactivadas hasta configurarlas en `gem-fusion.base-chance-by-level`. Si falta una tasa, no se consume ninguna gema.

Para resultados de nivel 101 o superior también debe existir una tabla de bonificaciones para el nivel resultante. Si falta, se cancela la operación sin consumir materiales.

## Identidad y límites conocidos

El archivo `plugins/AETHERIUM-SoloLeveling/gem-identities.yml` conserva el UUID y el jugador que posee cada gema. La identidad se reclama al iniciar sesión, recoger o fusionar. Al soltar una gema en el mundo se libera para permitir el intercambio mediante drop/recogida. Las copias detectadas entre jugadores o dentro del inventario se anulan.

Este registro protege las operaciones de jugadores y reconexiones; todavía no inspecciona cofres, barriles, shulkers, ender chests, entidades guardadas en chunks descargados ni transferencias por plugins externos. Esa cobertura requiere integrar eventos de inventario/contenedor y los plugins que muevan objetos.

## Configuración

- `gem-fusion.base-chance-by-level`: probabilidad base por nivel de material, entre 0.0 y 1.0.
- `gem-bonuses.profiles`: tablas explícitas para bonificaciones secundarias.
- `gem-effects.primary/secondary/caps`: mapeos y topes para atributos vanilla.

No se inventan tasas, pesos ni topes pendientes. El catalizador VIP y el coste en AC no se consumen todavía porque falta definir el objeto/flujo de compra y el precio por nivel.

## Compilar

Requiere JDK 21:

```bash
gradle clean build
```

El JAR se genera en `build/libs/`.
