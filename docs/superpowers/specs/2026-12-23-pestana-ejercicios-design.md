# Pestaña Ejercicios y marcas en la ficha

## Para qué
Un sitio fijo donde ver todos los ejercicios por grupo muscular y, de cada uno, su ficha con las marcas
personales. La ficha es la misma desde el día y desde la pestaña.

## Qué se construye
- **Quinta pestaña abajo, «Ejercicios»**, entre Rutinas y Progreso: Calendario, Hoy, Rutinas, Ejercicios, Progreso.
  - Buscador arriba (mismo filtro que «Ver lista»: sin acentos, por nombre, material, grupo, alias y músculos).
  - Grupos plegados: Pecho, Espalda, Hombro, Brazos, Pierna, Glúteos, Gemelos, Abdomen, Cardio, Propios.
    Cada cabecera lleva el número de ejercicios. Al buscar, los grupos con resultados se despliegan.
  - Salen los 161 de la lista. Dentro de cada grupo, primero los que ya has hecho (con la mejor marca a la
    derecha, p. ej. «80 kg × 6»), luego el resto en el orden de la lista.
  - **Propios**: ejercicios de fuerza usados que no están en la lista. **Cardio**: los ejercicios de cardio usados.
    Grupos vacíos no salen.
  - Tocar un ejercicio de fuerza abre la ficha. Tocar uno de cardio abre su historial (no tiene ficha).
- **Marcas en la ficha a pantalla completa**, debajo de la animación, sin título. Cuadrícula 2×2, estilo de
  los cuadros de Progreso pero más pequeños:
  - Mejor marca | Gráfica (la misma de Historial, en pequeño). Tocar la gráfica abre el historial completo.
  - Veces realizado | Última vez («hace 5 días · 70 kg × 8»).
  - Si nunca se ha hecho, la cuadrícula no sale.
  - En la vista pequeña no salen marcas.
- **Día**: se quita la ⓘ junto al nombre. En el menú ⋮ del ejercicio, «Ver historial» pasa a «Ver ficha».
  En fuerza abre la ficha; en cardio abre el historial (mismo texto en los dos).

## Fuera
Consejos de entrenamiento (después). Cambiar el contenido de Progreso o de Historial.

## Enfoques
1. **Reutilizar** la ficha (`ExerciseInfoSheet`), el filtro de `CatalogPicker` y los cálculos de Historial
   (`historyOf`, sesiones y mejor marca). Elegido: todo lo necesario ya existe y la ficha queda igual en todas partes.
2. Pantalla nueva de detalle por ejercicio en lugar de la ficha: duplicaría la ficha. Descartado.
3. Meter la lista en Rutinas: la llena y mezcla dos cosas. Descartado por el usuario.

## Decisiones del constructor
- Cálculo de marcas en Kotlin puro sobre `observeAllDays()`, con pruebas.
- Mismas reglas que Historial para «mejor marca» y emparejamiento por nombre + material.
- Icono de la pestaña: mancuerna dibujada en `GymIcons`.
