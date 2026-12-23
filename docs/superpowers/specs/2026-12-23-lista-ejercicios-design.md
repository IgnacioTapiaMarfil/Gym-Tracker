# Lista de ejercicios con ficha (músculos y animación)

Fecha: 2026-12-23 · Boceto aprobado: `2026-12-23-lista-ejercicios-boceto.html` (versión 3, en esta misma carpeta)

## Para qué

La app pasa a traer una lista de ejercicios habituales. Cada uno tiene una ficha que enseña qué músculos trabaja (un cuerpo por delante y por detrás con los músculos en rojo) y, en los más comunes, una animación corta de cómo empieza y cómo acaba el movimiento.

Es el primer paso de una idea mayor: que la app aconseje cuándo subir peso o repeticiones, o cambiar de ejercicio. Para eso necesita saber qué es cada ejercicio (músculos, si es compuesto o de aislamiento) y tener alternativas por músculo. Los consejos **no** entran en este proyecto.

## Objetivos

- Lista de unos 150–200 ejercicios de fuerza habituales, en español. Cada entrada es **nombre + material**, igual que ahora («Press de hombro | Mancuernas» y «Press de hombro | Máquina» son dos entradas).
- Cada entrada guarda: músculos principales, músculos secundarios y si es compuesto o de aislamiento.
- Ficha de cada ejercicio, abierta con un ⓘ junto al nombre (en los días y en las rutinas):
  - **Ventana pequeña** que sale desde abajo: los dos cuerpos a la izquierda, la animación a la derecha y una línea con los músculos.
  - Una **flecha** la amplía a **pantalla completa**: primero los cuerpos grandes con la leyenda «Principal» / «Secundarios» y debajo la animación con «Inicio» y «Final». Otra flecha la reduce, y tocar fuera la cierra.
- En el diálogo de añadir ejercicio, un botón **«Ver lista»** abre la lista agrupada por músculo principal, con buscador.
- **Animación propia solo para los 30–40 ejercicios más comunes.** El resto enseña solo los cuerpos.
- Al escribir el nombre de un ejercicio, las sugerencias incluyen la lista además de los ejercicios ya usados.
- Los ejercicios que ya existen se vinculan solos con la lista si coinciden en nombre y material.
- Los ejercicios propios siguen existiendo, y se les pueden marcar los músculos para que tengan ficha.

## Lo que no entra

- Los consejos de progresión (subir peso, repeticiones, cambiar de ejercicio).
- Rangos de repeticiones por ejercicio.
- Animaciones para todos los ejercicios: se irán añadiendo en versiones posteriores.
- Instrucciones escritas de cómo hacer el ejercicio.
- Una pestaña nueva en la barra de abajo.

## Lo que haría que fracasase aunque funcione

- Cambiar datos del usuario: nombres, series y notas de días y rutinas no se tocan. (La app sigue en pruebas y nadie más la tiene, así que la migración no es crítica; se usa la automática porque cuesta poco.)
- Que la app obligue a elegir de la lista y no deje crear ejercicios propios.
- Que el dibujo no se parezca al boceto aprobado (proporción de 8 cabezas, músculos separados por líneas finas, muñeco sencillo).
- Textos largos: los de la interfaz son escuetos, sin segundas frases que expliquen.

## Restricciones

- Android, Kotlin, Jetpack Compose y Room, como el resto de la app (minSdk 26, Compose BOM fijado a 2026.09.00).
- Colores y tipografía del diseño de la app (`ui/theme`). Rojo de músculo trabajado `#FF5247`; los secundarios, el mismo rojo al 55 %.
- La app funciona sin conexión: la lista, los dibujos y las animaciones van dentro de la app, sin imágenes descargadas ni fotos.
- Nada de imágenes de terceros: el cuerpo y el muñeco son dibujos propios (los datos de los trazos están en el boceto).
- La base de datos está en la versión 3 con migraciones automáticas; la siguiente es la 4.

## Enfoques considerados

1. **Animaciones por tipo de movimiento**: unas 20 animaciones base (press tumbado, remo, curl…) que se adaptan al material y a la inclinación del banco; casi todos los ejercicios tendrían animación desde el principio, pero menos fiel en los raros.
2. **Animación propia solo para los más comunes** *(elegido)*: 30–40 ejercicios con su animación dibujada una a una, más fiel; el resto solo con los cuerpos, y las animaciones se añaden con el tiempo.
3. **Traducir la base abierta free-exercise-db** (descartado antes de elegir): trae unos 580 ejercicios de fuerza, pero en inglés, con muchos de kettlebell y strongman, y con músculos poco detallados («shoulders», «chest») que desaprovechan el dibujo.

El usuario eligió el 2. La lista la escribimos nosotros; free-exercise-db (dominio público) se usa solo para comprobar que no falta ningún ejercicio habitual.

## Cómo se construye (decidido)

### La lista

- Va **dentro de la app como datos fijos** (no en la base de datos), así que no necesita migración y crece con cada actualización.
- Campos de cada entrada: nombre, material (uno de `Gear.all`), lista de músculos principales, lista de secundarios, compuesto o aislamiento, y opcionalmente la animación que le corresponde y nombres alternativos para reconocerlo.
- Los músculos son los del dibujo: cuello, trapecio, hombro frontal, hombro lateral, hombro posterior, pecho superior, pecho (inferior), serrato, bíceps, braquial, antebrazo, abdominales, oblicuos, redondo, dorsal, lumbares, tríceps, glúteo medio, glúteos, abductores, aductores, cuádriceps, isquios, gemelos y tibial. (El sartorio está dibujado, pero no se marca como trabajado.) En la leyenda, «pecho superior» y «pecho» se muestran juntos como «Pecho» cuando van los dos.

### Vincular ejercicios

- Un ejercicio del usuario está en la lista si su `exerciseKey(nombre, material)` coincide con el de una entrada o con uno de sus nombres alternativos. La comparación ya ignora mayúsculas y espacios; además debe ignorar las tildes («Jalon» = «Jalón»).
- No se renombra nada en los datos del usuario: la vinculación se calcula al mostrar.

### Ficha

- El ⓘ va junto al nombre del ejercicio, porque tocar la fila ya despliega sus series.
- Ventana pequeña y pantalla completa como en el boceto. Si el ejercicio no tiene animación, la ventana pequeña enseña solo los cuerpos y la leyenda.
- Cardio no tiene ficha (no lleva ⓘ).

### Ejercicios propios

- Su ficha enseña los cuerpos sin nada marcado y un botón para marcar músculos.
- Los músculos marcados se guardan por `exerciseKey`, en una tabla nueva (versión 4 de la base de datos, migración automática que solo añade la tabla).

### Dibujos

- El cuerpo (delante y detrás) y el muñeco se pasan del boceto a Compose: mismos trazos, misma proporción, mismo estilo. El boceto tiene los trazos del cuerpo y el muñeco del press banca con su cálculo de codo.
- Cada animación son dos posturas (inicio y final) y el material; la app interpola entre ellas en bucle: quieto arriba, baja despacio, pausa, sube.

## Lo que queda a quien lo construya

- La lista concreta de 150–200 ejercicios con sus músculos y su tipo.
- Qué 30–40 llevan animación. Propuesta de partida:
  - **Pecho:** press banca (barra, mancuernas), press inclinado (barra, mancuernas), aperturas con mancuernas, cruces en polea, fondos, flexiones.
  - **Espalda:** dominadas, jalón al pecho, remo con barra, remo con mancuerna, remo en polea baja, peso muerto.
  - **Hombro:** press militar, press de hombro con mancuernas, elevaciones laterales, pájaros, face pull, encogimientos.
  - **Brazos:** curl con barra, curl con mancuernas, curl martillo, extensión de tríceps en polea, press francés.
  - **Pierna:** sentadilla, prensa, extensión de cuádriceps, curl femoral, zancadas, peso muerto rumano, hip thrust, gemelos en máquina, sentadilla búlgara.
  - **Abdomen:** crunch, plancha, elevación de piernas.
- Cómo se representa por dentro cada animación (posturas, material, banco).
- La pantalla para marcar músculos de un ejercicio propio.
- Si los músculos de ejercicios propios entran en la exportación CSV. Mi propuesta: sí, porque el CSV es la copia de seguridad del usuario, y sin romper la importación de archivos antiguos.
- Pruebas: vinculación por nombre y material (con tildes, mayúsculas y alternativos), leyenda (pecho superior + pecho → «Pecho»), migración 3 → 4 sin pérdida de datos, y exportar/importar con músculos propios.
