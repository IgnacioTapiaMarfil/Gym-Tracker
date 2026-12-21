package com.example.gymtracker.ui.sheet

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Arrastrar ejercicios para cambiarlos de orden (se mantiene pulsado uno y se mueve).
 *
 * El ejercicio arrastrado sigue al dedo con [offset]. Cuando su centro pasa el centro del vecino,
 * se avisa con [onMove] para que la lista los intercambie; [onDrop] llega al soltar.
 * Solo se intercambia con elementos cuya clave es un id de ejercicio (Long), así que la cabecera
 * o "Añadir ejercicio" no se mueven.
 */
@Stable
class ReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val onStart: () -> Unit,
    private val onMove: (from: Long, to: Long) -> Unit,
    private val onDrop: () -> Unit,
) {
    var draggingKey by mutableStateOf<Long?>(null)
        private set

    private var initialOffset by mutableIntStateOf(0)
    private var dragged by mutableFloatStateOf(0f)
    private var scrollJob: Job? = null

    private fun info(key: Any?): LazyListItemInfo? =
        listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    /** Cuánto hay que desplazar el ejercicio arrastrado para que quede bajo el dedo. */
    val offset: Float
        get() = info(draggingKey)?.let { initialOffset + dragged - it.offset } ?: 0f

    fun start(key: Long) {
        val item = info(key) ?: return
        onStart()
        draggingKey = key
        initialOffset = item.offset
        dragged = 0f
    }

    fun drag(dy: Float) {
        val key = draggingKey ?: return
        dragged += dy
        val item = info(key) ?: return
        val top = item.offset + offset
        val center = top + item.size / 2f
        val visible = listState.layoutInfo.visibleItemsInfo
        val next = visible.firstOrNull { it.index == item.index + 1 }?.takeIf { it.key is Long }
        val previous = visible.firstOrNull { it.index == item.index - 1 }?.takeIf { it.key is Long }
        val target = when {
            next != null && center > next.offset + next.size / 2f -> next
            previous != null && center < previous.offset + previous.size / 2f -> previous
            else -> null
        }
        if (target != null) {
            // La lista intenta mantener arriba el mismo elemento aunque cambie de sitio; si es uno de
            // los dos que se intercambian, se desplazaría de golpe. Así se queda donde está.
            val first = listState.firstVisibleItemIndex
            if (item.index == first || target.index == first) {
                listState.requestScrollToItem(first, listState.firstVisibleItemScrollOffset)
            }
            onMove(key, target.key as Long)
        }

        // Cerca de los bordes, la lista se desplaza sola poco a poco.
        val start = listState.layoutInfo.viewportStartOffset
        val end = listState.layoutInfo.viewportEndOffset
        val over = when {
            top < start -> top - start
            top + item.size > end -> top + item.size - end
            else -> 0f
        }.coerceIn(-40f, 40f)
        if (over != 0f && scrollJob?.isActive != true) {
            scrollJob = scope.launch { listState.scrollBy(over) }
        }
    }

    fun end() {
        if (draggingKey == null) return
        draggingKey = null
        dragged = 0f
        onDrop()
    }
}
