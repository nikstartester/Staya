package com.xando.pet_details.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xando.core.api_models.NetworkException
import com.xando.core.api_models.NotFoundException
import com.xando.core.api_models.ServerUnavailableException
import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetRelation
import com.xando.core.models.pet.PetRelations
import com.xando.design.ui.snackbar.SnackbarType
import com.xando.design.ui.snackbar.StayaSnackbarData
import com.xando.feature.pet_details.R
import com.xando.pet_details.domain.DeletePetUseCase
import com.xando.pet_details.domain.GetPetDetailsUseCase
import com.xando.pet_details.domain.ObserveNetworkConnectionUseCase
import com.xando.pet_details.domain.SetPetRelationUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.xando.core.design.R as RDesign

/**
 * ViewModel экрана карточки питомца.
 *
 * @param petId Идентификатор питомца.
 */
@HiltViewModel(assistedFactory = PetDetailsViewModel.Factory::class)
internal class PetDetailsViewModel @AssistedInject constructor(
    @Assisted private val petId: String,
    private val getPetDetailsUseCase: GetPetDetailsUseCase,
    private val setPetRelation: SetPetRelationUseCase,
    private val deletePet: DeletePetUseCase,
    observeNetworkConnectionUseCase: ObserveNetworkConnectionUseCase,

    ) : ViewModel() {

    private companion object {
        const val TAG = "PetDetailsViewModel"
    }

    /**@SelfDocumented*/
    @AssistedFactory
    interface Factory {
        /**@SelfDocumented*/
        fun create(petId: String): PetDetailsViewModel
    }

    // TODO: заполнять activeRemindersCount из напоминаний питомца, когда появится их фича
    private val _uiState = MutableStateFlow(PetDetailsUiState())

    /**
     * Состояние экрана карточки питомца.
     */
    val uiState: StateFlow<PetDetailsUiState> = _uiState.asStateFlow()

    private val _events = Channel<PetDetailsEvent>(capacity = Channel.UNLIMITED)

    /**
     * Одноразовые события экрана карточки питомца.
     */
    val events: Flow<PetDetailsEvent> = _events.receiveAsFlow()

    private var refreshJob: Job? = null

    /** Признак того, что экран уже закрывается из-за пропавшего питомца: закрыть его нужно один раз. */
    private var isClosingAsUnavailable = false

    init {
        viewModelScope.launch {
            getPetDetailsUseCase(petId).collect(::onPetChanged)
        }
        viewModelScope.launch {
            // Первая эмиссия загружает карточку; новая версия — обновляет при восстановлении сети.
            observeNetworkConnectionUseCase()
                .map { it.version }
                .distinctUntilChanged()
                .collect { refresh() }
        }
    }

    /**
     * Повторяет загрузку карточки после ошибки.
     */
    fun onRetryClick() {
        refresh()
    }

    /**
     * Сохраняет отметку о чужом питомце по нажатию на вариант переключателя: нажатие на выбранный вариант
     * снимает отметку. Экран сразу показывает новую отметку, при ошибке возвращает прежнюю. Пока отметка
     * сохраняется, новые нажатия игнорируются.
     *
     * @param relation Нажатый вариант.
     */
    fun onRelationClick(relation: PetRelation) {
        val state = _uiState.value
        if (state.relationInProgress != null) return

        val newRelation = relation.takeUnless { it == state.myRelation }
        _uiState.update { it.copy(myRelation = newRelation, relationInProgress = relation) }

        viewModelScope.launch {
            try {
                setPetRelation(petId, newRelation)
                _events.trySend(PetDetailsEvent.ShowSnackbar(relationSavedSnackbar(newRelation)))
            } catch (th: Throwable) {
                ensureActive()
                _uiState.update { it.copy(myRelation = it.pet?.myRelation) }
                showRequestError(th)
            } finally {
                _uiState.update { it.copy(relationInProgress = null) }
            }
        }
    }

    /**
     * Открывает диалог удаления питомца.
     */
    fun onDeleteClick() {
        _uiState.update { it.copy(isDeleteDialogVisible = true) }
    }

    /**
     * Закрывает диалог удаления питомца.
     */
    fun onDeleteDismiss() {
        _uiState.update { it.copy(isDeleteDialogVisible = false) }
    }

    /**
     * Удаляет питомца и закрывает экран. При ошибке закрывает только диалог.
     */
    fun onDeleteConfirm() {
        if (_uiState.value.isDeleting) return

        _uiState.update { it.copy(isDeleting = true) }

        viewModelScope.launch {
            try {
                deletePet(petId)
                // isDeleting не сбрасывается: пропажа питомца из базы после удаления — не повод для сообщения
                _uiState.update { it.copy(isDeleteDialogVisible = false) }
                _events.trySend(PetDetailsEvent.NavigateBack)
            } catch (th: Throwable) {
                ensureActive()
                _uiState.update { it.copy(isDeleting = false, isDeleteDialogVisible = false) }
                showRequestError(th)
            }
        }
    }

    private fun onPetChanged(pet: PetDetail?) {
        if (pet == null) return

        _uiState.update { state ->
            state.copy(
                pet = pet,
                // Пока отметка сохраняется, экран показывает новую, а не ту, что в базе
                myRelation = if (state.relationInProgress == null) pet.myRelation else state.myRelation,
            )
        }
    }

    private fun refresh() {
        refreshJob?.cancel()

        _uiState.update { it.copy(isRefreshFailed = false) }

        refreshJob = viewModelScope.launch {
            try {
                getPetDetailsUseCase.refresh(petId)
            } catch (th: Throwable) {
                ensureActive()
                showRequestError(th)
                if (th !is NotFoundException) _uiState.update { it.copy(isRefreshFailed = true) }
            }
        }
    }

    /**
     * Сообщает об ошибке запроса [th]: для пропавшего питомца закрывает экран, для остальных ошибок
     * показывает snackbar. Отмену корутины пробрасывает дальше.
     */
    private fun showRequestError(th: Throwable) {
        val message = when (th) {
            is NotFoundException -> {
                closeAsUnavailable()
                return
            }

            is NetworkException -> StayaSnackbarData.noInternet()
            is ServerUnavailableException -> StayaSnackbarData.serverUnavailable()
            else -> {
                Log.w(TAG, th)
                StayaSnackbarData.unknown()
            }
        }
        _events.trySend(PetDetailsEvent.ShowSnackbar(message))
    }

    /**
     * Закрывает экран с сообщением, что питомца больше нет. О пропаже может сообщить и ошибка запроса, и
     * локальная база, поэтому повторные вызовы ничего не делают.
     */
    private fun closeAsUnavailable() {
        if (isClosingAsUnavailable) return
        isClosingAsUnavailable = true

        val message = StayaSnackbarData(
            type = SnackbarType.ACCENT,
            messageResId = R.string.pet_details_unavailable,
            iconRes = RDesign.drawable.design_ic_error_24px,
        )
        _events.trySend(PetDetailsEvent.ShowSnackbar(message))
        _events.trySend(PetDetailsEvent.NavigateBack)
    }

    private fun relationSavedSnackbar(relation: PetRelation?) = when (relation) {
        PetRelation.FRIENDS -> StayaSnackbarData(
            type = SnackbarType.SUCCESS,
            messageResId = R.string.pet_details_relation_friends_saved,
            iconRes = RDesign.drawable.design_ic_check_24px,
        )

        PetRelation.NOT_FRIENDS -> StayaSnackbarData(
            type = SnackbarType.ACCENT,
            messageResId = R.string.pet_details_relation_not_friends_saved,
            iconRes = RDesign.drawable.design_ic_error_24px,
        )

        null -> StayaSnackbarData(
            type = SnackbarType.ACCENT,
            messageResId = R.string.pet_details_relation_removed,
        )
    }
}

/** Отметка текущего пользователя о питомце; у своих питомцев её не бывает. */
private val PetDetail.myRelation: PetRelation?
    get() = (relations as? PetRelations.OtherView)?.myRelation
