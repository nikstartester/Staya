package com.xando.pet_details.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.xando.navigation_api.NavigationController
import com.xando.navigation_api.features.pet_details.PetDetailsKey
import com.xando.navigation_api.features.pet_form.PetFormKey
import com.xando.pet_details.presentation.PetDetailsScreen
import com.xando.pet_details.presentation.PetDetailsViewModel

/**
 * Регистрирует navigation entries для модуля pet_details.
 *
 * @param navigationController Контроллер навигации приложения.
 */
internal fun EntryProviderScope<NavKey>.petDetailsEntryBuilder(navigationController: NavigationController) {
    entry<PetDetailsKey> { key ->
        PetDetailsScreen(
            viewModel = hiltViewModel<PetDetailsViewModel, PetDetailsViewModel.Factory>(
                creationCallback = { factory -> factory.create(key.petId) }
            ),
            onBackClick = { navigationController.navigateBack() },
            onEditClick = { navigationController.navigateTo(PetFormKey(key.petId)) },
            // TODO: список пользователей с отметкой, когда появится его экран
            onRelationsClick = {},
            // TODO: профиль человека, когда появится его экран
            onOwnerClick = {},
            // TODO: управление хозяевами питомца, когда появится его экран
            onOwnersClick = {},
            // TODO: напоминания питомца, когда появится их экран
            onRemindersClick = {},
            // TODO: создание напоминания, когда появится его экран
            onAddReminderClick = {},
        )
    }
}
