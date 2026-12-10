package com.xando.pet_details.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xando.core.models.pet.PetRelation
import com.xando.design.ui.theme.extendedColors

private val ToggleMinHeight = 48.dp
private val ProgressStrokeWidth = 2.dp

/** Варианты переключателя слева направо. */
private val RelationOptions = listOf(PetRelation.NOT_FRIENDS, PetRelation.FRIENDS)

/**
 * Переключатель отметки текущего пользователя о чужом питомце: «Не дружим» и «Дружим». Выбранный вариант
 * подсвечен цветом отметки и галочкой, на сохраняемом вместо галочки крутится индикатор.
 *
 * @param selected Выбранная отметка; `null`, если её нет.
 * @param inProgress Вариант, нажатие на который сейчас сохраняется; пока он есть, переключатель не нажимается.
 * @param onClick Обработчик нажатия на вариант, в том числе на уже выбранный.
 */
@Composable
internal fun PetRelationToggle(
    selected: PetRelation?,
    inProgress: PetRelation?,
    onClick: (PetRelation) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        RelationOptions.forEachIndexed { index, relation ->
            val isSelected = relation == selected
            SegmentedButton(
                selected = isSelected,
                onClick = { onClick(relation) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = RelationOptions.size),
                modifier = Modifier.heightIn(min = ToggleMinHeight),
                enabled = inProgress == null,
                colors = relationToggleColors(selectedColor = relation.color),
                icon = {
                    if (relation == inProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                            color = LocalContentColor.current,
                            strokeWidth = ProgressStrokeWidth,
                        )
                    } else {
                        SegmentedButtonDefaults.Icon(active = isSelected)
                    }
                },
                label = { Text(stringResource(relation.labelRes)) },
            )
        }
    }
}

/**
 * Цвета варианта переключателя. Пока отметка сохраняется, переключатель выглядит как обычно: о сохранении
 * говорит индикатор, а не посеревшие кнопки.
 */
@Composable
private fun relationToggleColors(selectedColor: Color): SegmentedButtonColors {
    val colors = MaterialTheme.extendedColors
    return SegmentedButtonDefaults.colors(
        activeContainerColor = colors.secondaryBackgroundColor,
        activeContentColor = selectedColor,
        activeBorderColor = colors.outlineColor,
        inactiveContainerColor = Color.Transparent,
        inactiveContentColor = colors.textColor,
        inactiveBorderColor = colors.outlineColor,
        disabledActiveContainerColor = colors.secondaryBackgroundColor,
        disabledActiveContentColor = selectedColor,
        disabledActiveBorderColor = colors.outlineColor,
        disabledInactiveContainerColor = Color.Transparent,
        disabledInactiveContentColor = colors.textColor,
        disabledInactiveBorderColor = colors.outlineColor,
    )
}
