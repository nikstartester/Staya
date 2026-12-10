package com.xando.design.ui.components.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.xando.design.ui.theme.StayaTheme
import com.xando.design.ui.theme.extendedColors

private val LoadingIndicatorSize = 20.dp
private val LoadingIndicatorStrokeWidth = 2.dp

/**
 * Диалог подтверждения действия с двумя кнопками.
 *
 * @param title Заголовок диалога.
 * @param confirmText Текст кнопки подтверждения.
 * @param dismissText Текст кнопки отказа.
 * @param onConfirm Обработчик подтверждения.
 * @param onDismiss Обработчик отказа. Вызывается и при закрытии диалога нажатием мимо него или кнопкой «Назад».
 * @param modifier Модификатор для кастомизации компонента.
 * @param text Пояснение под заголовком. Если `null`, диалог состоит только из заголовка и кнопок.
 * @param isLoading Признак выполнения подтверждённого действия: вместо текста кнопки подтверждения крутится
 * индикатор, а закрыть диалог нельзя — ни кнопками, ни нажатием мимо, ни кнопкой «Назад».
 */
//TODO: Пока цвета кнопок захардкожены (primaryTextColor, dangerColor), нужно сделать апи для кастомизации кнопок
@Composable
fun StayaConfirmationDialog(
    title: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    isLoading: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        properties = DialogProperties(dismissOnBackPress = !isLoading, dismissOnClickOutside = !isLoading),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.extendedColors.textColor
            )
        },
        text = text?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.extendedColors.textColor
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isLoading) {
                // Текст остаётся в разметке и во время загрузки, чтобы кнопки не сдвигались
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = confirmText,
                        modifier = Modifier.alpha(if (isLoading) 0f else 1f),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.extendedColors.dangerColor
                    )
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(LoadingIndicatorSize),
                            color = MaterialTheme.extendedColors.dangerColor,
                            strokeWidth = LoadingIndicatorStrokeWidth
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text(
                    text = dismissText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.extendedColors.primaryTextColor.copy(alpha = if (isLoading) 0.38f else 1f)
                )
            }
        }
    )
}

@Preview
@Composable
private fun StayaConfirmationDialogPreview() {
    StayaTheme {
        StayaConfirmationDialog(
            title = "Убрать питомца из стаи?",
            text = "Карточка, напоминания и история прогулок будут удалены у всех совладельцев. Восстановить не получится.",
            confirmText = "Убрать",
            dismissText = "Отмена",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun StayaConfirmationDialogLoadingPreview() {
    StayaTheme {
        StayaConfirmationDialog(
            title = "Убрать питомца из стаи?",
            text = "Карточка, напоминания и история прогулок будут удалены у всех совладельцев. Восстановить не получится.",
            confirmText = "Убрать",
            dismissText = "Отмена",
            onConfirm = {},
            onDismiss = {},
            isLoading = true,
        )
    }
}
