package com.xando.pet_details.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.xando.core.models.pet.PetRelation
import com.xando.design.ui.theme.extendedColors
import com.xando.feature.pet_details.R

/** Подпись отметки от лица текущего пользователя: «Дружим» или «Не дружим». */
@get:StringRes
internal val PetRelation.labelRes: Int
    get() = when (this) {
        PetRelation.FRIENDS -> R.string.pet_details_relation_friends
        PetRelation.NOT_FRIENDS -> R.string.pet_details_relation_not_friends
    }

/** Цвет отметки: дружба — цвет успеха, её отсутствие — цвет опасности. */
internal val PetRelation.color: Color
    @Composable
    @ReadOnlyComposable
    get() = when (this) {
        PetRelation.FRIENDS -> MaterialTheme.extendedColors.successColor
        PetRelation.NOT_FRIENDS -> MaterialTheme.extendedColors.dangerColor
    }
