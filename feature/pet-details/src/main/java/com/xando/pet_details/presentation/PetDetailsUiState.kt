package com.xando.pet_details.presentation

import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetRelation
import com.xando.design.ui.snackbar.StayaSnackbarData

/**
 * Состояние экрана карточки питомца.
 *
 * @property pet Питомец; `null`, пока его нет в локальной базе.
 * @property isRefreshFailed Признак того, что последнее обновление карточки с сервера не удалось.
 * @property isRefreshing Выполняется запрос обновления карточки.
 * @property myRelation Отметка текущего пользователя о чужом питомце в том виде, в каком её показывает экран:
 * пока отметка сохраняется, это уже новая отметка.
 * @property relationInProgress Вариант переключателя отметки, нажатие на который сейчас сохраняется; `null`,
 * если ничего не сохраняется.
 * @property activeRemindersCount Количество активных напоминаний питомца.
 * @property isDeleteDialogVisible Признак показа диалога удаления питомца.
 * @property isDeleting Признак того, что питомец удаляется.
 */
internal data class PetDetailsUiState(
    val pet: PetDetail? = null,
    val isRefreshFailed: Boolean = false,
    val isRefreshing: Boolean = false,
    val myRelation: PetRelation? = null,
    val relationInProgress: PetRelation? = null,
    val activeRemindersCount: Int = 0,
    val isDeleteDialogVisible: Boolean = false,
    val isDeleting: Boolean = false,
)

/**
 * Одноразовые события экрана карточки питомца.
 */
internal sealed interface PetDetailsEvent {

    /**
     * Показ snackbar.
     *
     * @property snackbarData Данные snackbar.
     */
    data class ShowSnackbar(val snackbarData: StayaSnackbarData) : PetDetailsEvent

    /**
     * Закрытие экрана.
     */
    data object NavigateBack : PetDetailsEvent
}
