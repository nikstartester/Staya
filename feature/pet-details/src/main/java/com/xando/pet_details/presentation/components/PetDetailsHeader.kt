package com.xando.pet_details.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetRelation
import com.xando.core.models.pet.PetStatus
import com.xando.design.ui.components.label.StayaLabel
import com.xando.design.ui.components.label.StayaLabelSize
import com.xando.design.ui.theme.extendedColors
import com.xando.design.utils.formatAge
import com.xando.feature.pet_details.R
import java.time.LocalDate
import com.xando.core.design.R as RDesign

private val PhotoPlaceholderIconSize = 72.dp

/** Непрозрачность фона метки отметки: сквозь неё чуть видно фото. */
private const val RELATION_LABEL_BACKGROUND_ALPHA = 0.92f

/**
 * Фон шапки карточки питомца: фото на всю ширину под статус-баром, а без фото — заглушка.
 */
@Composable
internal fun PetHeaderBackground(pet: PetDetail, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.extendedColors.primaryUnaccentedBackgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        if (pet.photoUrl != null) {
            // Миниатюра обычно уже в кеше после списка: она видна, пока грузится фото в исходном размере
            AsyncImage(
                model = pet.photoThumbnailUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            AsyncImage(
                model = pet.photoUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                painter = painterResource(RDesign.drawable.design_ic_pets_24px),
                contentDescription = null,
                modifier = Modifier.size(PhotoPlaceholderIconSize),
                tint = MaterialTheme.extendedColors.placeholderIconColor,
            )
        }
    }
}

/**
 * Строка заголовка внизу шапки карточки питомца: кличка с возрастом, статус и отметка текущего
 * пользователя. На фото текст светлый, на заглушке — тёмный.
 *
 * @param pet Питомец.
 * @param myRelation Отметка текущего пользователя о чужом питомце; `null`, если её нет.
 */
@Composable
internal fun PetHeaderTitle(pet: PetDetail, myRelation: PetRelation?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = petTitle(pet),
            modifier = Modifier.weight(1f),
            color = if (pet.photoUrl != null) {
                MaterialTheme.extendedColors.contrastTextColor
            } else {
                MaterialTheme.extendedColors.textColor
            },
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PetStatusLabel(pet.status)
            myRelation?.let { PetRelationLabel(it) }
        }
    }
}

/** Кличка с возрастом, например «Бруно, 1 год и 8 месяцев»; только кличка, если дата рождения не разбирается. */
@Composable
private fun petTitle(pet: PetDetail): String {
    val resources = LocalResources.current
    val age = remember(pet.birthDate, resources) {
        runCatching { LocalDate.parse(pet.birthDate) }.getOrNull()?.let { formatAge(resources, it) }
    }
    return if (age == null) pet.name else stringResource(R.string.pet_details_title, pet.name, age)
}

@Composable
private fun PetStatusLabel(status: PetStatus) {
    val colors = MaterialTheme.extendedColors
    val (textRes, containerColor, contentColor) = when (status) {
        PetStatus.READY_TO_SOCIALIZE -> Triple(
            RDesign.string.design_pet_status_ready_to_socialize,
            colors.statusReadyBackgroundColor,
            colors.statusReadyBackgroundTextColor,
        )

        PetStatus.IN_HEAT -> Triple(
            RDesign.string.design_pet_status_in_heat,
            colors.statusHeatBackgroundColor,
            colors.statusHeatBackgroundTextColor,
        )

        PetStatus.DO_NOT_APPROACH -> Triple(
            RDesign.string.design_pet_status_do_not_approach,
            colors.statusAvoidBackgroundColor,
            colors.statusAvoidBackgroundTextColor,
        )

        // Подписи для неизвестного статуса нет
        PetStatus.UNKNOWN -> return
    }

    StayaLabel(
        text = stringResource(textRes),
        size = StayaLabelSize.MEDIUM,
        containerColor = containerColor,
        contentColor = contentColor,
    )
}

@Composable
private fun PetRelationLabel(relation: PetRelation) {
    StayaLabel(
        text = stringResource(relation.labelRes),
        size = StayaLabelSize.MEDIUM,
        containerColor = MaterialTheme.extendedColors.backgroundColor.copy(alpha = RELATION_LABEL_BACKGROUND_ALPHA),
        contentColor = relation.color,
    )
}
