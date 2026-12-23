# AETHERIUM — Sistema de Gemas
## Especificación oficial de diseño

Este documento reúne las reglas y decisiones aprobadas para el sistema de gemas de AETHERIUM. Es una especificación de desarrollo; no representa todavía una implementación ejecutable.

## 1. Colección inicial de gemas

Las primeras diez gemas están dedicadas exclusivamente a beneficios del jugador:

1. **Rubí de Sangre:** daño físico y mágico.
2. **Esmeralda Vital:** vida máxima.
3. **Zafiro Glacial:** resistencia física.
4. **Amatista Arcana:** poder mágico/maná.
5. **Topacio Solar:** resistencia al fuego.
6. **Aguamarina:** velocidad de movimiento.
7. **Ámbar Salvaje:** altura de salto.
8. **Ónix Abisal:** visión nocturna.
9. **Citrino Voltáico:** velocidad de ataque.
10. **Gema Primordial:** regeneración de vida y maná.

Las futuras categorías serán independientes: gemas PvP, para mobs, armas, armaduras, bestias/monturas y NPC. No mezclar sus reglas con la colección de beneficios del jugador.

## 2. Niveles y bonificación principal

- Las gemas comienzan en nivel 1.
- Fórmula aprobada para el beneficio principal: nivel × 0,50%.
- Referencias: nivel 10 = 5%; nivel 50 = 25%; nivel 100 = 50%; nivel 150 = 75%; nivel 200 = 100%.
- Los efectos especiales y resistencias deben tener límites propios para impedir inmunidades o desequilibrios. No asumir que 100% es aceptable para todos los atributos.
- Los beneficios de varias gemas equipadas se combinan con límites y balance por definir.

## 3. Ranuras y objetos

- Cada jugador dispone de exactamente cinco ranuras de gemas.
- No puede equipar más de una gema del mismo tipo; las cinco equipadas deben ser diferentes.
- Las gemas son objetos físicos reales de Minecraft: visibles en el suelo, inventario y mano.
- Cada gema debe tener nombre, nivel, categoría, icono/modelo y metadatos de identidad que impidan falsificaciones y duplicaciones.
- Se prevén texturas y modelos personalizados.

## 4. Drops de mobs

- Cada mob realiza una tirada probabilística independiente. No existe contador de garantía o pity.
- En mobs de nivel 1–50, los drops son impredecibles y muy aleatorios. Puede caer una gema pronto o pasar mucho tiempo sin obtener ninguna.
- Los mobs de mayor nivel tienen mayor probabilidad de soltar gemas.
- Se realizan tres tiradas independientes: (1) si cae una gema, (2) qué tipo cae y (3) qué nivel tiene.
- El nivel de la gema es independiente del nivel del mob. Ejemplo: un mob nivel 50 puede soltar una gema nivel 37; un zombie nivel 5 puede soltar una gema nivel 2.
- Cualquier mob puede soltar excepcionalmente una gema hasta tres niveles por encima de su propio nivel. Las probabilidades concretas de +1, +2 y +3 quedan pendientes.
- Cualquier jugador puede recoger inmediatamente cualquier drop del suelo. No hay protección ni prioridad para quien mató al mob.

### Aviso de hallazgo superior al nivel del mob

Mostrar cuando un mob suelte una gema de nivel superior al suyo:

**HALLAZGO EXTRAORDINARIO**

¡Los dioses han sonreído! Un monstruo ha dejado caer una gema superior a su propio nivel

— El Arquitecto de AETHERIUM

Cuando sea posible, incluir el nombre y nivel de la gema.

## 5. Las cinco etapas de fusión

### Etapa 1 — Fusión Tradicional (niveles 1–50)

- Se fusionan cinco gemas del mismo tipo y mismo nivel.
- El resultado es una gema del mismo tipo, un nivel superior.
- Comienza con cinco gemas nivel 1 y termina produciendo una gema nivel 50 a partir de cinco gemas nivel 49.
- Obtener la primera gema nivel 50 desbloquea permanentemente la Etapa 2.
- El desbloqueo ocurre tanto si la gema 50 se obtiene por fusión como por drop.

### Mensaje de desbloqueo de Etapa 2

**✦ NUEVA ETAPA DE EVOLUCIÓN ✦**

¡Has obtenido tu primera gema de nivel 50!

Has alcanzado un nuevo escalón en el camino de la creación.

¡Has desbloqueado la FUSIÓN AVANZADA!

Instrucciones:
1. Coloca cinco gemas del mismo nivel.
2. Puedes combinar diferentes tipos de gemas.
3. Cada tipo tendrá más posibilidades de aparecer según la cantidad de espacios que ocupe.
4. El resultado será una gema de un nivel superior.
5. Si utilizas cinco gemas del mismo tipo, obtendrás ese mismo tipo en el siguiente nivel.

«Has aprendido a transformar incluso aquello que parecía no tener relación. La creación no tiene un único camino.»

— El Arquitecto de AETHERIUM

### Etapa 2 — Fusión Avanzada (niveles 51–100)

- Comienza usando cinco gemas nivel 50 para producir nivel 51.
- Progresa hasta producir nivel 100 usando cinco gemas nivel 99.
- Se requieren cinco gemas del mismo nivel, pero pueden ser de distintos tipos.
- El tipo de resultado se pondera por la cantidad de gemas de cada tipo entre los cinco materiales.
- Ejemplos: 3 Rubíes + 1 Esmeralda + 1 Zafiro = ponderación Rubí 60%, Esmeralda 20%, Zafiro 20%; 2 Rubíes + 2 Zafiros + 1 Amatista = 40%, 40%, 20%; cinco tipos distintos = 20% cada uno.
- Cinco gemas del mismo tipo garantizan ese tipo como resultado.
- Estas ponderaciones determinan el tipo del resultado, no la probabilidad de éxito de la fusión.
- Obtener la primera gema nivel 100, por fusión o drop, desbloquea permanentemente la Etapa 3.

### Mensaje de desbloqueo de Etapa 3

**✦ ASCENSIÓN DEL MAESTRO ✦**

¡Has alcanzado el nivel 100 de las gemas!

Has superado los límites de la creación y demostrado que tu camino no conoce fronteras.

¡Has desbloqueado la FUSIÓN MASTER!

A partir de ahora, podrás fusionar cinco gemas del mismo nivel, incluso si pertenecen a diferentes tipos.

Nuevos poderes desbloqueados:
- Las fusiones podrán crear gemas de nivel 101 en adelante.
- Cada gema MASTER podrá despertar una bonificación secundaria aleatoria.
- Las bonificaciones tendrán cinco rarezas: Normal, Rara, Épica, Legendaria y Divina.
- Cuanto más extraordinaria sea la rareza, más especial será el poder obtenido.

«Has aprendido a dominar la creación, pero aún no conoces todos sus secretos. No confundas el poder con la perfección: incluso los Maestros tienen un camino por recorrer.»

— El Arquitecto de AETHERIUM

### Etapa 3 — Fusión MASTER (niveles 101–150)

- Comienza usando cinco gemas nivel 100 para producir nivel 101.
- Produce niveles 101–150; la primera gema nivel 150 desbloquea permanentemente la Etapa 4, tanto si se obtiene por fusión como por drop.
- Mantiene la fusión de cinco gemas del mismo nivel, con tipos mezclados permitidos y tipo de resultado ponderado por cantidad de cada tipo. Cinco iguales garantizan el mismo tipo.
- Cada gema de esta etapa obtiene una bonificación secundaria adicional a su efecto principal.
- Las bonificaciones secundarias tienen rarezas Normal, Rara, Épica, Legendaria y Divina.
- Las probabilidades de rareza, valores, escalado, topes y tabla de atributos quedan pendientes de balance.

### Etapa 4 — Fusión Trascendental (niveles 151–200)

- Comienza usando cinco gemas nivel 150 para producir nivel 151.
- Termina al obtener la primera gema nivel 200; esta desbloquea permanentemente la Etapa 5, por fusión o drop.
- Mantiene las reglas de fusión de las etapas 2 y 3: cinco gemas del mismo nivel; tipos mezclados; tipo resultante ponderado por cantidad; cinco iguales garantizan el tipo.
- Cada gema tiene su efecto principal y **dos bonificaciones secundarias independientes**.
- Las dos bonificaciones pueden ser atributos diferentes y tener rarezas distintas. Se permiten combinaciones extraordinarias.
- Los valores de los bonus secundarios se clasifican por porcentaje según la tabla de la sección 6.

#### Mensajes de calidad para gemas de nivel 151–200

La categoría del resultado se determina por la combinación de las rarezas de sus dos bonificaciones, no por el nivel 151 ni por ser la primera gema de esa etapa.

**Común — ✦ UN NUEVO PODER DESPIERTA ✦**

¡Una nueva fuerza ha despertado en tu gema.

Las energías de la creación han tomado un camino inesperado. Una de sus bonificaciones revela un potencial que merece ser reconocido.

«Incluso los pequeños descubrimientos pueden conducir a grandes destinos».

— El Arquitecto de AETHERIUM

**Notable — ✧ UNA BENDICIÓN INESPERADA ✧**

¡Una combinación digna de admiración!

Las fuerzas que habitan en esta gema han despertado con una armonía poco habitual. Su poder comienza a destacar entre las creaciones conocidas.

«La fortuna favorece a quienes se atreven a desafiar los límites».

— El Arquitecto de AETHERIUM

**Extraordinario — ✦ NACIMIENTO DE UNA RELIQUIA ✦**

¡Una creación excepcional ha despertado!

Las fuerzas de la creación han convergido de una manera casi imposible.

Dos poderes extraordinarios han nacido en una misma gema. Sus atributos, sus rarezas y su combinación la convierten en una pieza digna de ser recordada.

No todas las gemas están destinadas a ser iguales. Algunas nacen para trascender la propia creación.

— El Arquitecto de AETHERIUM

**Legendario — ✧ EL COSMOS HA SIDO TESTIGO ✧**

¡NI LOS DIOSES ESPERABAN SEMEJANTE CREACIÓN!

Las constelaciones han detenido su danza.

Los antiguos dioses han vuelto sus miradas hacia este mundo.

Las entidades que observan desde más allá de las estrellas han quedado maravilladas.

Incluso aquellos que conocen los secretos de la creación no pueden ocultar su asombro.

Una gema ha nacido con una combinación de poderes tan extraordinaria que desafía las probabilidades del destino.

Los dioses la contemplan. Las constelaciones la celebran. Y las entidades susurran su nombre entre los mundos.

«¿Qué clase de destino aguarda a quien porta semejante creación?»

— El Arquitecto de AETHERIUM

#### Reglas de repetición de estos anuncios

- Los anuncios Común y Notable solo aparecen cuando la nueva gema supera claramente la mejor combinación anterior del jugador en su progresión de calidad. No se repiten por resultados iguales o inferiores.
- Los anuncios Extraordinario y Legendario se muestran cada vez que se obtiene una gema que cumpla la categoría.
- La progresión de reconocimiento avanza desde Común/Notable hasta Extraordinario y después Legendario.
- La métrica matemática para decidir cuándo una combinación supera claramente a otra queda pendiente de definición.
- El anuncio Legendario es mundial e incluye jugador, nombre y nivel de gema y sus bonificaciones.

### Etapa 5 — Ascensión Absoluta (nivel 201 en adelante)

- Se desbloquea al obtener la primera gema nivel 200, por fusión o drop.
- Comienza usando cinco gemas nivel 200 para producir nivel 201.
- Mantiene las reglas de fusión de la Etapa 4.
- Cada gema tiene su efecto principal y **tres bonificaciones secundarias independientes**.
- Las tres bonificaciones pueden ser atributos diferentes y cada una puede tener su propia rareza.
- Se permiten combinaciones extraordinarias, incluso tres bonificaciones Divinas en una gema, con probabilidad extremadamente baja.
- El nivel máximo de esta etapa aún no está definido.

#### Mensaje de desbloqueo de Etapa 5

**✦ EL ÚLTIMO UMBRAL ✦**

¡HAS ALCANZADO EL NIVEL 200!

Has recorrido un camino que muy pocos podrían soportar.

Has dominado las fuerzas de la creación, superado los límites de los grandes maestros y despertado poderes que parecían pertenecer únicamente a los dioses.

Las constelaciones brillan ante tu presencia.

Los antiguos dioses contemplan tu ascenso en silencio.

Y las entidades que habitan más allá de los mundos comienzan a comprender que algo extraordinario está por suceder.

¡HAS DESBLOQUEADO LA ETAPA FINAL: ASCENSIÓN ABSOLUTA!

A partir de ahora podrás crear gemas de nivel 201 en adelante.

Nuevos poderes aguardan tu descubrimiento:
- Cada gema tendrá tres bonificaciones secundarias independientes.
- Cada bonificación podrá alcanzar una rareza Divina.
- Las combinaciones extraordinarias podrán dar origen a gemas únicas.

«Has llegado hasta el último umbral conocido. Pero recuerda, aventurero: incluso al final de la creación, siempre puede existir algo que jamás haya sido descubierto».

— El Arquitecto de AETHERIUM

Este mensaje se muestra una sola vez por jugador al obtener su primera gema nivel 200, por fusión o drop. El desbloqueo es permanente.

## 6. Rareza de cada bonificación secundaria

La rareza individual de cada bonus se determina por su porcentaje:

| Rareza | Porcentaje |
|---|---:|
| Común | 5%–10% |
| Rara | 11%–20% |
| Épica | 21%–30% |
| Legendaria | 31%–40% |
| Divina | 41%–50% |

Cada bonus se clasifica de forma independiente. En Etapa 4 hay dos; en Etapa 5 hay tres. La rareza no depende del nivel de la gema.

## 7. Anuncios mundiales de alta rareza para Etapa 5

Estos mensajes se aplican a gemas de nivel 201 en adelante. Se repiten cada vez que se obtiene una gema que cumple las condiciones e incluyen jugador, nombre/nivel de gema y todas sus bonificaciones.

### Dos o tres bonificaciones Legendarias — EL MILAGRO DE LA CREACIÓN

**✧ EL MILAGRO DE LA CREACIÓN ✧**

¡UNA GEMA QUE DESAFÍA A LOS PROPIOS DIOSES!

Algo imposible acaba de suceder...

Las fuerzas más antiguas del universo han convergido en una sola creación.

Tres poderes Divinos habitan ahora en una misma gema.

Los dioses han guardado silencio.

Las constelaciones han alterado su brillo.

Las entidades primordiales han despertado de su letargo para contemplar semejante acontecimiento.

Incluso aquellos que presenciaron el nacimiento del universo jamás imaginaron que una creación así pudiera existir.

No has encontrado una simple gema. Has obtenido una obra maestra que desafía las leyes de la existencia.

«Creíste que habías alcanzado el límite del poder... pero acabas de demostrar que los límites también pueden romperse».

— El Arquitecto de AETHERIUM

**Condición aprobada:** dos o tres bonificaciones Legendarias. El mensaje se conserva con este texto aprobado aunque su frase “Tres poderes Divinos” no coincide literalmente con la condición; revisar esa línea antes de implementar para evitar anunciar información incorrecta. El anuncio es mundial y se repite en cada obtención que cumpla la condición.

### Dos o tres bonificaciones Divinas — EL APOGEO DE LOS DIOSES

**✧ EL APOGEO DE LOS DIOSES ✧**

¡LA CREACIÓN HA SUPERADO A SUS PROPIOS CREADORES!

¡Esto no debería haber sido posible!

Tres bendiciones Divinas han convergido en una misma gema.

Los antiguos dioses han abandonado sus tronos para contemplar este acontecimiento.

Las constelaciones resplandecen como nunca antes.

Las entidades primordiales, testigos del nacimiento de incontables mundos, han quedado sin palabras.

Por primera vez, incluso los seres que dieron forma a la creación contemplan algo que parece escapar a su propio entendimiento.

No existe palabra suficiente para describir semejante poder. No has alcanzado la perfección: has creado algo que ni los dioses podían imaginar.

«Hoy no contemplamos a una creación nuestra. Hoy contemplamos algo que ha conseguido superar nuestras propias expectativas».

— El Arquitecto de AETHERIUM

**Condición aprobada:** dos o tres bonificaciones Divinas en una gema nivel 201 o superior. Anuncio mundial, repetido en cada obtención que cumpla la condición. Incluir jugador, nombre/nivel de gema y sus tres bonificaciones. Como la condición permite dos Divinas, ajustar el texto dinámico para que diga “Dos” o “Tres” según corresponda.

## 8. Mensajes generales de fusión

### Éxito

**BENDICIÓN DE LA CREACIÓN**

¡Los dioses han reconocido tu esfuerzo!

Las cinco gemas se han unido y una nueva fuerza ha despertado.

«La paciencia forja el poder. Que esta nueva gema sea testigo de tu ascenso. Sigue adelante, aventurero.»

— El Arquitecto de AETHERIUM

El mensaje de éxito muestra nombre y nivel de la gema obtenida.

### Fallo

**LA MISERICORDIA DE LOS DIOSES**

Los dioses se apiadaron de ti...

Te permiten conservar una de tus cinco gemas.

«No confundas su misericordia con un error. El Arquitecto conoce las leyes de la creación.»

— El Arquitecto de AETHERIUM

En caso de fallo se destruyen cuatro gemas y se devuelve exactamente una, la de menor nivel. Si todas son del mismo nivel, se devuelve una de ellas.

### Reglas generales de fusión y consumibles

- Las cinco gemas solo se consumen al confirmar la fusión.
- La fusión tradicional tiene una probabilidad base que disminuye según el nivel objetivo; la única referencia confirmada es que nivel 1 a 2 tiene 100% base.
- El usuario definió que se puede insertar una gema de nivel superior entre los cinco materiales para aumentar la probabilidad, pero la interacción con las etapas avanzadas aún debe aclararse.
- Se puede pagar moneda AC para subir la probabilidad; el coste aumenta con el nivel objetivo y debe mostrarse antes de confirmar.
- Un Catalizador VIP de Fusión (tienda de dinero real) agrega +50 puntos porcentuales, máximo uno por fusión; la probabilidad final no puede superar 100%.
- No se han definido todavía las probabilidades de éxito/fallo para las etapas avanzadas. No asumir que usan las mismas tasas que la fusión tradicional.
- En caso de fallo se conserva una gema según las reglas anteriores.

## 9. Los Secretos de la Creación

Sistema aprobado de secretos ocultos que los jugadores descubren por su cuenta:

- No mostrar todas las combinaciones en interfaces.
- No revelar automáticamente condiciones secretas.
- Los secretos pueden relacionarse con niveles, combinaciones, ubicaciones, misiones o acontecimientos del mundo.
- Registrar quién descubre cada secreto por primera vez.
- Otorgar recompensas especiales por descubrimientos originales.
- Permitir que los jugadores compartan sus descubrimientos.
- Anunciar mundialmente el primer descubrimiento de un secreto legendario, firmado por el Arquitecto de AETHERIUM.

## 10. Pendientes de diseño antes de implementar

No inventar estos parámetros; deben acordarse y balancearse:

1. Probabilidades de drop por nivel de mob y probabilidades de gema +1/+2/+3.
2. Probabilidades de éxito/fallo de las fusiones avanzadas y reglas de gema de nivel superior como material.
3. Tabla de atributos secundarios disponibles y compatibilidad de atributos.
4. Probabilidades de cada rareza y generación de porcentajes dentro de sus rangos.
5. Topes de acumulación y balance de atributos, especialmente resistencias, daño, velocidad y regeneración.
6. Métrica para comparar si un resultado Común/Notable supera claramente la mejor gema anterior.
7. Definición matemática de combinaciones Extraordinarias y Legendarias en Etapa 4.
8. Nivel máximo de la Etapa 5.
9. Revisar el texto de “EL MILAGRO DE LA CREACIÓN” para que su redacción dinámica concuerde con la condición de dos o tres bonificaciones Legendarias.
10. Diseñar la persistencia de desbloqueos y anuncios por jugador, evitando duplicados y garantizando que drop y fusión disparen los mismos eventos.

---
**Estado:** diseño consolidado según decisiones aprobadas por el usuario. Pendiente de integración en el código fuente del proyecto.


## 11. Implementación técnica — versión 0.3.0

- Se incorpora `GemAttributeService`: suma bonificaciones principales y secundarias por atributo, limita el total mediante `gem-effects.caps` y aplica un único modificador identificable del plugin.
- El motor se actualiza al equipar o retirar gemas y al entrar/reaparecer el jugador.
- Los mapeos y topes están vacíos de forma predeterminada. No se activa un balance inventado.
- El sistema de equipamiento comprueba UUID repetidos en los inventarios y ranuras equipadas de los jugadores conectados, y descarta identidades/tipos duplicados al reconstruir el loadout.
- Límite conocido: esta protección no sustituye un registro global persistente de identidades para todos los contenedores, entidades de objetos y chunks descargados.
- Los atributos personalizados (maná, magia, resistencias especiales y regeneración propia de AETHERIUM) quedan pendientes de integración con sus sistemas correspondientes.

## 12. Implementación técnica — versión 0.4.0

- Se añade un registro persistente `gem-identities.yml` que asocia UUID de gema con el propietario que la tiene. Se valida al entrar, recoger, soltar y fusionar. Una copia detectada entre jugadores se anula; al soltar el objeto se libera la identidad para permitir intercambios normales.
- Se conecta `/gemas fusionar` al inventario Bukkit. El servicio selecciona cinco objetos individuales compatibles, verifica las identidades y la tasa configurada, vuelve a validar los slots y solo entonces consume materiales.
- Etapa Tradicional (materiales de nivel 1–49): cinco gemas del mismo nivel y tipo. Desde nivel 50: cinco del mismo nivel, tipos mezclables y resultado ponderado por cantidad de cada tipo.
- Éxito: consume las cinco y entrega una gema del siguiente nivel. Fallo: consume cuatro y conserva una.
- La única tasa activa predeterminada es nivel 1 -> 2 al 100%, que ya estaba confirmada. Los demás niveles no permiten fusionar hasta que se configure su tasa.
- Para crear niveles 101+, la tabla de bonificaciones del nivel resultante debe existir antes de consumir materiales.
- El catalizador VIP y el coste en AC no están conectados todavía: no se definió cómo se identifica/consume el catalizador ni la fórmula de coste.
- Límite de la protección: el registro persistente cubre inventarios de jugadores, objetos recogidos y fusión; aún no escanea todos los contenedores ni transferencias de plugins externos.
