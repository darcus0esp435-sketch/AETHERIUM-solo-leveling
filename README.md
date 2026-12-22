# AETHERIUM — Solo Leveling

Proyecto de desarrollo del sistema de progresión, gemas y fusiones de AETHERIUM.

> **Estado inicial:** documentación de reglas aprobadas. La implementación debe integrarse sobre el código fuente auténtico del mod; este documento no sustituye las clases originales ni modifica un JAR compilado.

## 1. Gemas y bonificaciones

- Cada gema puede tener dos bonificaciones secundarias.
- Las dos bonificaciones se generan de forma independiente: pueden corresponder a atributos distintos y tener rarezas diferentes.
- Se permiten combinaciones extraordinarias para que cada gema pueda ser única.
- Los anuncios especiales se emiten mundialmente cada vez que se obtiene una gema que cumpla la condición.

## 2. Hallazgo extraordinario

**HALLAZGO EXTRAORDINARIO**

> ¡Los dioses han sonreído! Un monstruo ha dejado caer una gema superior a su propio nivel.

Firma: **— El Arquitecto de AETHERIUM**

## 3. Gema legendaria

**✧ EL MILAGRO DE LA CREACIÓN ✧**

Se activa cuando una gema obtiene **2 o 3 bonificaciones secundarias Legendarias**, cada una con un valor entre **31 % y 40 %**.

El anuncio mundial incluye el jugador, el nombre y nivel de la gema y todas las bonificaciones secundarias con sus valores. Se muestra cada vez que se obtiene una gema que cumpla la condición.

## 4. Gema divina

**✧ EL APOGEO DE LOS DIOSES ✧**

Se activa cuando una gema es de **nivel 201 o superior** y posee **2 o 3 bonificaciones secundarias Divinas**.

El anuncio mundial incluye el jugador, el nombre y nivel de la gema y todas las bonificaciones secundarias con sus valores. Se muestra cada vez que se obtiene una gema que cumpla la condición. Es independiente de **EL MILAGRO DE LA CREACIÓN**.

## 5. Fusión de gemas — reglas aprobadas para 0.8.0

- Una fusión utiliza cinco gemas participantes.
- Si falla, se destruyen cuatro gemas y se devuelve siempre una: la gema de menor nivel.
- Si tiene éxito, se entrega una sola gema de nivel superior.
- Se permite como máximo un catalizador VIP por fusión.
- La devolución de la gema de menor nivel en caso de fallo es intencional y debe explicarse claramente para que no parezca un error.

**Fallo — LA MISERICORDIA DE LOS DIOSES**

El mensaje debe explicar que la fusión falló, que cuatro gemas se perdieron y que se conservó la gema de menor nivel por misericordia divina.

**Éxito — BENDICIÓN DE LA CREACIÓN**

El mensaje debe anunciar el éxito e identificar la gema obtenida y su nivel.

## 6. Criterios técnicos

1. Preservar las funciones existentes del mod.
2. No editar ni reconstruir un JAR binario como sustituto del código fuente.
3. Integrar la lógica en las clases y eventos reales del proyecto, respetando su arquitectura y versión de Minecraft/Fabric.
4. Validar en servidor la generación, fusión, consumo de gemas y anuncios para evitar duplicaciones o resultados manipulados por el cliente.
5. Probar límites de rareza y nivel, cantidades consumidas/devueltas y uso del catalizador VIP.
6. No declarar una compilación correcta hasta ejecutar el build sobre el proyecto fuente completo.

## 7. Requisito para implementar y compilar

Al iniciar este trabajo, el repositorio no contenía archivos de proyecto ni código fuente. Para implementar los sistemas sin inventar clases, dependencias ni formatos de datos, hace falta incorporar el **código fuente auténtico de la versión 0.7.0** (proyecto completo, no solamente el JAR). Con esa base se integrarán las reglas aprobadas y se preparará la versión 0.8.0.

## Historial

- Documento inicial: reglas aprobadas para gemas, anuncios especiales y fusiones.
