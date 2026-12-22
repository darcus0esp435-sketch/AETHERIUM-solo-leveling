# AETHERIUM Solo Leveling

Plugin independiente para Paper 1.21.x / Java 21.

## Estado inicial

- Estructura Gradle y punto de entrada del plugin.
- Registro de las diez gemas iniciales.
- Modelo lógico de gema y fórmula base: nivel × 0,50%.
- Especificación oficial: [docs/SISTEMA-DE-GEMAS.md](docs/SISTEMA-DE-GEMAS.md).

## Compilar

Requiere JDK 21 y Gradle 8.10 o compatible:

```bash
gradle build
```

El JAR se genera en `build/libs/`.

## Próximos módulos

1. Objetos físicos con PersistentDataContainer e identidad propia.
2. Cinco ranuras por jugador y restricción de tipos repetidos.
3. Drops aleatorios por mob y avisos extraordinarios.
4. Motor de fusión y desbloqueos de las cinco etapas.
5. Bonificaciones secundarias, rarezas y anuncios.
6. Secretos de la creación y persistencia de descubrimientos.

Las tasas de éxito, probabilidades de rareza y topes de atributos que aún no fueron acordados no se fijan por defecto.
