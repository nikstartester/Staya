package com.xando.pet_details.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xando.design.ui.theme.extendedColors
import com.xando.feature.pet_details.R
import com.xando.core.design.R as RDesign

private val LeadingIconSize = 20.dp

/**
 * Действия хозяина с питомцем: напоминания и, для основного владельца, удаление.
 *
 * @param activeRemindersCount Количество активных напоминаний питомца.
 * @param canDelete Признак того, что питомца можно удалить: это может только основной владелец.
 * @param onRemindersClick Обработчик нажатия на напоминания.
 * @param onAddReminderClick Обработчик нажатия на добавление напоминания.
 * @param onDeleteClick Обработчик нажатия на удаление питомца.
 */
@Composable
internal fun PetActions(
    activeRemindersCount: Int,
    canDelete: Boolean,
    onRemindersClick: () -> Unit,
    onAddReminderClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ActionItem(
            text = stringResource(R.string.pet_details_reminders),
            color = MaterialTheme.extendedColors.textColor,
            onClick = onRemindersClick,
            trailingText = if (activeRemindersCount > 0) {
                pluralStringResource(R.plurals.pet_details_reminders_active, activeRemindersCount, activeRemindersCount)
            } else {
                stringResource(R.string.pet_details_reminders_none)
            },
        )
        ActionItem(
            text = stringResource(R.string.pet_details_add_reminder),
            color = MaterialTheme.extendedColors.primaryTextColor,
            onClick = onAddReminderClick,
            leadingIconRes = RDesign.drawable.design_ic_add_24px,
        )
        if (canDelete) {
            ActionItem(
                text = stringResource(R.string.pet_details_delete),
                color = MaterialTheme.extendedColors.dangerColor,
                onClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun ActionItem(
    text: String,
    color: Color,
    onClick: () -> Unit,
    @DrawableRes leadingIconRes: Int? = null,
    trailingText: String? = null,
) {
    ListItem(
        headlineContent = { Text(text = text, color = color) },
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        leadingContent = leadingIconRes?.let { iconRes ->
            {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(LeadingIconSize),
                    tint = color,
                )
            }
        },
        trailingContent = trailingText?.let { trailing ->
            {
                Text(
                    text = trailing,
                    color = MaterialTheme.extendedColors.unaccentedTextColor,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
