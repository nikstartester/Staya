package com.xando.pet_details.presentation.components.collapsing_header

import androidx.compose.animation.core.animate
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * Состояние сворачивания с неизменяемыми границами, созданное через [rememberHeaderCollapseState].
 *
 * @param collapseStart Скролл в пикселях, при котором заголовок шапки подходит к нижнему краю панели.
 * @param collapseDistance Высота заголовка в пикселях: столько он проходит до полного скрытия под панелью.
 */
@Stable
internal class HeaderCollapseState(
    private val scrollState: ScrollState,
    private val collapseStart: Int,
    private val collapseDistance: Int,
) {

    /**
     * Доля сворачивания от 0 (шапка видна) до 1 (строка заголовка уехала под панель). Вне участка
     * сворачивания не меняется, поэтому скролл за его пределами не вызывает обновлений.
     */
    val progress: Float by derivedStateOf {
        ((scrollState.value - collapseStart).toFloat() / collapseDistance).coerceIn(0f, 1f)
    }

    /**
     * Добавляет скроллящемуся содержимому место до конца сворачивания. Если оно помещается во видимую
     * область, высота остаётся прежней и шапка не сворачивается.
     */
    fun scrollableContentHeight(contentHeight: Int): Int {
        val viewportHeight = scrollState.viewportSize
        if (contentHeight <= viewportHeight) return contentHeight
        return maxOf(contentHeight, viewportHeight + collapseStart + collapseDistance)
    }

    /**
     * Расстояние в пикселях до ближайшего края перехода; 0 вне участка сворачивания.
     */
    fun snapDistance(): Int {
        val progress = progress
        if (progress == 0f || progress == 1f) return 0
        val target = if (progress < 0.5f) collapseStart else collapseStart + collapseDistance
        return target - scrollState.value
    }
}

/**
 * Оставляет внизу место для полного сворачивания, если скроллящегося содержимого для этого мало.
 *
 * Ставится после `verticalScroll`: скролл получает увеличенную высоту, а содержимое измеряется один раз.
 * State читается при измерении, без рекомпозиции.
 */
internal fun Modifier.collapsibleMinHeight(collapseState: HeaderCollapseState): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = collapseState.scrollableContentHeight(placeable.height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(placeable.width, height) { placeable.place(0, 0) }
    }

/**
 * Создаёт [HeaderCollapseState] для скролла со сворачивающейся шапкой.
 *
 * @param headerHeight Высота шапки вместе со статус-баром, который она занимает.
 * @param titleHeight Высота строки заголовка внизу шапки в пикселях.
 */
@Composable
internal fun rememberHeaderCollapseState(
    scrollState: ScrollState,
    headerHeight: Dp,
    titleHeight: Int,
): HeaderCollapseState {
    val density = LocalDensity.current
    val topBarBottom = WindowInsets.statusBars.getTop(density) +
        with(density) { TopAppBarDefaults.TopAppBarExpandedHeight.roundToPx() }
    val titleTop = with(density) { headerHeight.roundToPx() } - titleHeight

    val collapseStart = titleTop - topBarBottom
    // До первого измерения заголовка его высота 0; берём 1, чтобы не делить на ноль.
    val collapseDistance = titleHeight.coerceAtLeast(1)

    return remember(scrollState, collapseStart, collapseDistance) {
        HeaderCollapseState(scrollState, collapseStart, collapseDistance)
    }
}

/**
 * Добавляет доводку до ближайшего края перехода после обычного броска скролла.
 */
@Composable
internal fun rememberHeaderSnapFlingBehavior(collapseState: HeaderCollapseState): FlingBehavior {
    val defaultFlingBehavior = ScrollableDefaults.flingBehavior()
    return remember(collapseState, defaultFlingBehavior) {
        HeaderSnapFlingBehavior(collapseState, defaultFlingBehavior)
    }
}

/**
 * Вызывается и при отпускании пальца без скорости, поэтому доводка работает после медленного скролла.
 */
private class HeaderSnapFlingBehavior(
    private val collapseState: HeaderCollapseState,
    private val defaultFlingBehavior: FlingBehavior,
) : FlingBehavior {

    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val velocityLeft = with(defaultFlingBehavior) { this@performFling.performFling(initialVelocity) }

        val snapDistance = collapseState.snapDistance()
        if (snapDistance != 0) {
            var scrolled = 0f
            animate(initialValue = 0f, targetValue = snapDistance.toFloat()) { value, _ ->
                scrolled += scrollBy(value - scrolled)
            }
        }
        return velocityLeft
    }
}
