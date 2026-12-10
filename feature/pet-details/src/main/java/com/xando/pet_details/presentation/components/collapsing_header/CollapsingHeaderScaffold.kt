package com.xando.pet_details.presentation.components.collapsing_header

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.xando.design.ui.theme.extendedColors

private val TopScrimHeight = 144.dp
private val BottomScrimHeight = 160.dp

/** Затемнение под статус-баром и кнопками, чтобы они читались на светлой картинке. */
private val TopScrim = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent))

/** Затемнение под строкой заголовка, чтобы она читалась на светлой картинке. */
private val BottomScrim = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)))

/**
 * Каркас экрана со сворачивающейся шапкой.
 *
 * Шапка прокручивается вместе с [content]. Когда строка заголовка внизу шапки подходит к верхней панели,
 * панель проявляется и показывает [title], а заголовок шапки исчезает. Над картинкой также меняется цвет
 * иконок и проступает фон экрана. Скролл, остановленный посреди перехода, доводится до ближайшего края.
 *
 * Прогресс читается при отрисовке и в [snapshotFlow], чтобы скролл не вызывал рекомпозицию.
 *
 * @param title Заголовок свёрнутой панели.
 * @param hasHeaderImage Признак того, что в шапке картинка: пока она видна, кнопки и иконки статус-бара
 * светлые, а под ними и под строкой заголовка лежат затемнения.
 * @param headerBackground Фон шапки на всю её площадь: картинка или заглушка.
 * @param headerTitle Строка заголовка внизу шапки.
 * @param navigationIcon Кнопка слева в панели. Передайте полученный [ColorProducer] в `tint` у `Icon`,
 * чтобы цвет обновлялся при отрисовке.
 * @param actions Кнопки справа в панели, с цветом иконок как у [navigationIcon].
 * @param headerHeight Высота шапки вместе со статус-баром, который она занимает.
 * @param content Содержимое под шапкой.
 */
@Composable
internal fun CollapsingHeaderScaffold(
    title: String,
    hasHeaderImage: Boolean,
    headerBackground: @Composable BoxScope.() -> Unit,
    headerTitle: @Composable () -> Unit,
    navigationIcon: @Composable (iconTint: ColorProducer) -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.(iconTint: ColorProducer) -> Unit = {},
    headerHeight: Dp = 300.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    var headerTitleHeight by remember { mutableIntStateOf(0) }
    val collapseState = rememberHeaderCollapseState(scrollState, headerHeight, headerTitleHeight)
    val collapseProgress = { collapseState.progress }

    StatusBarIconsEffect(hasHeaderImage = hasHeaderImage, collapseProgress = collapseProgress)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState, flingBehavior = rememberHeaderSnapFlingBehavior(collapseState))
                .collapsibleMinHeight(collapseState),
        ) {
            CollapsingHeader(
                height = headerHeight,
                hasHeaderImage = hasHeaderImage,
                collapseProgress = collapseProgress,
                onTitleHeightChange = { headerTitleHeight = it },
                backgroundContent = headerBackground,
                titleContent = headerTitle,
            )
            content()
        }
        CollapsingTopBar(
            title = title,
            hasHeaderImage = hasHeaderImage,
            collapseProgress = collapseProgress,
            navigationIcon = navigationIcon,
            actions = actions,
        )
    }
}

/**
 * Фон и заголовок шапки с затемнением над картинкой.
 *
 * @param onTitleHeightChange Высота заголовка в пикселях, задающая длину перехода.
 */
@Composable
private fun CollapsingHeader(
    height: Dp,
    hasHeaderImage: Boolean,
    collapseProgress: () -> Float,
    onTitleHeightChange: (Int) -> Unit,
    backgroundContent: @Composable BoxScope.() -> Unit,
    titleContent: @Composable () -> Unit,
) {
    val screenBackgroundColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        backgroundContent()
        if (hasHeaderImage) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(BottomScrimHeight)
                    .background(BottomScrim),
            )
            // Фон экрана проступает поверх картинки так же, как проявляется фон панели
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawRect(
                            color = screenBackgroundColor,
                            alpha = toolbarRevealFraction(collapseProgress()),
                        )
                    },
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .onSizeChanged { onTitleHeightChange(it.height) }
                .graphicsLayer {
                    alpha = headerTitleAlpha(collapseProgress())
                },
        ) {
            titleContent()
        }
    }
}

/** Верхняя панель поверх прокручиваемой шапки. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CollapsingTopBar(
    title: String,
    hasHeaderImage: Boolean,
    collapseProgress: () -> Float,
    navigationIcon: @Composable (iconTint: ColorProducer) -> Unit,
    actions: @Composable RowScope.(iconTint: ColorProducer) -> Unit,
) {
    val containerColor = MaterialTheme.colorScheme.background
    val expandedIconColor = MaterialTheme.extendedColors.contrastIconColor
    val collapsedIconColor = MaterialTheme.extendedColors.iconColor
    val revealFraction = { toolbarRevealFraction(collapseProgress()) }
    // Icon читает цвет при отрисовке, не подписывая композицию кнопок на скролл.
    val iconTint = remember(collapseProgress, hasHeaderImage, expandedIconColor, collapsedIconColor) {
        ColorProducer {
            if (hasHeaderImage) {
                lerp(expandedIconColor, collapsedIconColor, iconDarkeningFraction(collapseProgress()))
            } else {
                collapsedIconColor
            }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (hasHeaderImage) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TopScrimHeight)
                    .graphicsLayer { alpha = 1f - revealFraction() }
                    .background(TopScrim),
            )
        }
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer { alpha = revealFraction() },
                )
            },
            navigationIcon = { navigationIcon(iconTint) },
            actions = { actions(iconTint) },
            modifier = Modifier.drawBehind { drawRect(containerColor, alpha = revealFraction()) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Unspecified,
                titleContentColor = MaterialTheme.extendedColors.textColor,
            ),
        )
    }
}

/**
 * Наблюдает за скроллом без рекомпозиции и переключает иконки статус-бара. При уходе восстанавливает их.
 */
@Composable
private fun StatusBarIconsEffect(hasHeaderImage: Boolean, collapseProgress: () -> Float) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current

    LaunchedEffect(window, view, hasHeaderImage, collapseProgress) {
        val insetsController = WindowCompat.getInsetsController(window, view)
        val wereLightStatusBars = insetsController.isAppearanceLightStatusBars

        try {
            snapshotFlow {
                hasHeaderImage && collapseProgress() < LightStatusBarIconsMaxCollapseProgress
            }.collect { useLightIcons ->
                insetsController.isAppearanceLightStatusBars = !useLightIcons
            }
        } finally {
            insetsController.isAppearanceLightStatusBars = wereLightStatusBars
        }
    }
}
