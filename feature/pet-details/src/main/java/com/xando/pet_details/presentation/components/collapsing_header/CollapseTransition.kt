package com.xando.pet_details.presentation.components.collapsing_header

import androidx.compose.animation.core.EaseInQuad
import androidx.compose.animation.core.EaseOutQuad

/** Доля сворачивания шапки, с которой кнопки над картинкой начинают темнеть. */
private const val IconsDarkeningStartProgress = 0.4f

/** Доля сворачивания шапки, до которой иконки статус-бара остаются светлыми над картинкой. */
internal const val LightStatusBarIconsMaxCollapseProgress = 0.9f

/**
 * Проявление панели и фона поверх картинки: сначала медленно, к концу быстрее.
 */
internal fun toolbarRevealFraction(progress: Float): Float =
    EaseInQuad.transform(progress.coerceIn(0f, 1f))

/** Непрозрачность заголовка шапки: сначала быстро гаснет, к концу медленнее. */
internal fun headerTitleAlpha(progress: Float): Float =
    1f - EaseOutQuad.transform(progress.coerceIn(0f, 1f))

/** Переход цвета иконок, начинающийся с задержкой относительно появления панели. */
internal fun iconDarkeningFraction(progress: Float): Float {
    val fraction = ((progress - IconsDarkeningStartProgress) / (1f - IconsDarkeningStartProgress))
        .coerceIn(0f, 1f)
    return EaseInQuad.transform(fraction)
}
