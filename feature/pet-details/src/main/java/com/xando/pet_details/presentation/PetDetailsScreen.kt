package com.xando.pet_details.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetInterest
import com.xando.core.models.pet.PetRelation
import com.xando.core.models.pet.PetRelations
import com.xando.core.models.pet.PetViewerRole
import com.xando.core.pet_dictionary.labelRes
import com.xando.design.ui.components.button.StayaOutlinedButton
import com.xando.design.ui.components.dialog.StayaConfirmationDialog
import com.xando.design.ui.components.label.StayaLabel
import com.xando.design.ui.snackbar.LocalSnackbarController
import com.xando.design.ui.theme.extendedColors
import com.xando.feature.pet_details.R
import com.xando.pet_details.presentation.components.PetActions
import com.xando.pet_details.presentation.components.PetHeaderBackground
import com.xando.pet_details.presentation.components.PetHeaderTitle
import com.xando.pet_details.presentation.components.PetInfoCard
import com.xando.pet_details.presentation.components.PetRelationToggle
import com.xando.pet_details.presentation.components.PetRelationsSummary
import com.xando.pet_details.presentation.components.collapsing_header.CollapsingHeaderScaffold
import com.xando.pet_details.presentation.components.hasRelations
import com.xando.core.design.R as RDesign

/** Отступ между смысловыми блоками карточки. */
private val SectionSpacing = 24.dp

/**
 * Экран карточки питомца.
 *
 * @param viewModel ViewModel экрана.
 * @param onBackClick Обработчик нажатия «Назад».
 * @param onEditClick Открывает форму редактирования питомца.
 * @param onRelationsClick Открывает пользователей с отметкой о питомце.
 * @param onOwnerClick Открывает профиль хозяина; получает идентификатор пользователя.
 * @param onOwnersClick Открывает хозяев питомца.
 * @param onRemindersClick Открывает напоминания питомца.
 * @param onAddReminderClick Открывает создание напоминания для питомца.
 */
@Composable
internal fun PetDetailsScreen(
    viewModel: PetDetailsViewModel,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onRelationsClick: (PetRelation) -> Unit,
    onOwnerClick: (String) -> Unit,
    onOwnersClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onAddReminderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val snackbarController = LocalSnackbarController.current

    LaunchedEffect(Unit) {
        viewModel.events
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .collect { event ->
                when (event) {
                    is PetDetailsEvent.ShowSnackbar -> snackbarController.show(event.snackbarData)
                    PetDetailsEvent.NavigateBack -> onBackClick()
                }
            }
    }

    PetDetailsContent(
        state = state,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onRelationClick = viewModel::onRelationClick,
        onRelationsClick = onRelationsClick,
        onOwnerClick = onOwnerClick,
        onOwnersClick = onOwnersClick,
        onRemindersClick = onRemindersClick,
        onAddReminderClick = onAddReminderClick,
        onDeleteClick = viewModel::onDeleteClick,
        onRetryClick = viewModel::onRetryClick,
        modifier = modifier,
    )

    if (state.isDeleteDialogVisible) {
        StayaConfirmationDialog(
            title = stringResource(R.string.pet_details_delete_dialog_title),
            text = stringResource(R.string.pet_details_delete_dialog_text),
            confirmText = stringResource(R.string.pet_details_delete_dialog_confirm),
            dismissText = stringResource(R.string.pet_details_delete_dialog_dismiss),
            onConfirm = viewModel::onDeleteConfirm,
            onDismiss = viewModel::onDeleteDismiss,
            isLoading = state.isDeleting,
        )
    }
}

/**
 * Содержимое экрана по состоянию: карточка, если питомец есть в базе, иначе загрузка или ошибка загрузки.
 */
@Composable
internal fun PetDetailsContent(
    state: PetDetailsUiState,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onRelationClick: (PetRelation) -> Unit,
    onRelationsClick: (PetRelation) -> Unit,
    onOwnerClick: (String) -> Unit,
    onOwnersClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onAddReminderClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pet = state.pet
    if (pet == null) {
        PetDetailsPlaceholder(
            isLoadFailed = state.isRefreshFailed,
            onBackClick = onBackClick,
            onRetryClick = onRetryClick,
            modifier = modifier,
        )
        return
    }

    CollapsingHeaderScaffold(
        title = pet.name,
        hasHeaderImage = pet.photoUrl != null,
        headerBackground = { PetHeaderBackground(pet) },
        headerTitle = { PetHeaderTitle(pet = pet, myRelation = state.myRelation) },
        navigationIcon = { iconTint ->
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(RDesign.drawable.design_ic_arrow_back_24dp),
                    contentDescription = stringResource(R.string.pet_details_back),
                    tint = iconTint,
                )
            }
        },
        actions = { iconTint ->
            // Изменить питомца может только основной владелец
            if (pet.viewerRole == PetViewerRole.OWNER) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        painter = painterResource(RDesign.drawable.design_ic_edit_24dp),
                        contentDescription = stringResource(R.string.pet_details_edit),
                        tint = iconTint,
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        PetSections(
            state = state,
            pet = pet,
            onRelationClick = onRelationClick,
            onRelationsClick = onRelationsClick,
            onOwnerClick = onOwnerClick,
            onOwnersClick = onOwnersClick,
            onRemindersClick = onRemindersClick,
            onAddReminderClick = onAddReminderClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

/**
 * Блоки карточки под шапкой: интересы, отметки, сведения о питомце и действия с ним.
 */
@Composable
private fun PetSections(
    state: PetDetailsUiState,
    pet: PetDetail,
    onRelationClick: (PetRelation) -> Unit,
    onRelationsClick: (PetRelation) -> Unit,
    onOwnerClick: (String) -> Unit,
    onOwnersClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onAddReminderClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        if (pet.interests.isNotEmpty()) {
            PetInterests(pet.interests)
        }
        when (val relations = pet.relations) {
            is PetRelations.OwnerView -> if (relations.hasRelations) {
                PetRelationsSummary(relations = relations, onClick = onRelationsClick)
            }

            is PetRelations.OtherView -> PetRelationToggle(
                selected = state.myRelation,
                inProgress = state.relationInProgress,
                onClick = onRelationClick,
            )
        }
        PetInfoCard(
            pet = pet,
            isOwnersLoading = state.isRefreshing,
            onOwnerClick = onOwnerClick,
            onOwnersClick = onOwnersClick,
        )
        if (pet.viewerRole != PetViewerRole.OTHER) {
            PetActions(
                activeRemindersCount = state.activeRemindersCount,
                canDelete = pet.viewerRole == PetViewerRole.OWNER,
                onRemindersClick = onRemindersClick,
                onAddReminderClick = onAddReminderClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun PetInterests(interests: List<PetInterest>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        interests.forEach { interest ->
            StayaLabel(text = stringResource(interest.labelRes))
        }
    }
}

/**
 * Экран без карточки: питомца ещё нет в базе. Пока он грузится — индикатор, если загрузить не удалось —
 * сообщение и повтор.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PetDetailsPlaceholder(
    isLoadFailed: Boolean,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(RDesign.drawable.design_ic_arrow_back_24dp),
                            contentDescription = stringResource(R.string.pet_details_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoadFailed) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pet_details_load_error),
                        color = MaterialTheme.extendedColors.unaccentedTextColor,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    StayaOutlinedButton(
                        text = stringResource(R.string.pet_details_retry),
                        onClick = onRetryClick,
                    )
                }
            } else {
                CircularProgressIndicator()
            }
        }
    }
}
