package com.xando.navigation_api.features.pet_details

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Экран карточки питомца: своего, совладельческого или чужого.
 *
 * @property petId Идентификатор питомца.
 */
@Serializable
data class PetDetailsKey(val petId: String) : NavKey
