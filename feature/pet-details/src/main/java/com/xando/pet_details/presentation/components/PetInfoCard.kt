package com.xando.pet_details.presentation.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetOwnerRole
import com.xando.core.models.pet.PetSex
import com.xando.core.models.pet.PetViewerRole
import com.xando.core.models.user.UserSummary
import com.xando.core.pet_dictionary.labelRes
import com.xando.design.ui.theme.extendedColors
import com.xando.design.utils.formatShortName
import com.xando.feature.pet_details.R
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import com.xando.core.design.R as RDesign

private val CardShape = RoundedCornerShape(12.dp)

/** Сколько хозяев перечислять по именам: остальные сворачиваются в «и ещё N». */
private const val MAX_NAMED_OWNERS = 2

private const val GRAMS_SCALE = 3
private const val WEIGHT_FRACTION_DIGITS = 1

private val SkeletonWidth = 120.dp
private val SkeletonHeight = 14.dp
private val SkeletonShape = RoundedCornerShape(4.dp)
private const val SKELETON_MIN_ALPHA = 0.55f
private const val SKELETON_PULSE_MILLIS = 900

/**
 * Карточка с описанием питомца: порода, пол и вес, текст о питомце и хозяева.
 *
 * @param pet Питомец.
 * @param isOwnersLoading Признак того, что хозяева ещё могут подгрузиться: пока их нет, вместо имён
 * показывается заглушка. Если хозяев нет и ждать нечего, строки хозяев нет.
 * @param onOwnerClick Обработчик нажатия на хозяина; получает идентификатор пользователя.
 * @param onOwnersClick Обработчик нажатия на кнопку хозяев. Кнопка есть только у хозяев питомца.
 */
@Composable
internal fun PetInfoCard(
    pet: PetDetail,
    isOwnersLoading: Boolean,
    onOwnerClick: (String) -> Unit,
    onOwnersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val owners = pet.owners
        .filter { it.role != PetOwnerRole.INVITED }
        .sortedBy { it.role != PetOwnerRole.OWNER }
        .map { it.user }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.extendedColors.unaccentedBackgroundColor,
        contentColor = MaterialTheme.extendedColors.textColor,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = breedLine(pet),
                style = MaterialTheme.typography.titleMedium,
            )
            if (pet.description.isNotBlank()) {
                Text(
                    text = pet.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (owners.isNotEmpty() || isOwnersLoading) {
                OwnersRow(
                    owners = owners,
                    viewerRole = pet.viewerRole,
                    onOwnerClick = onOwnerClick,
                    onOwnersClick = onOwnersClick,
                )
            }
        }
    }
}

/** Порода, пол и вес: «Золотистый ретривер. Мальчик, 32 кг.». */
@Composable
private fun breedLine(pet: PetDetail): String = stringResource(
    R.string.pet_details_breed_line,
    stringResource(pet.breed.labelRes),
    stringResource(pet.sex.labelRes),
    formatWeightKg(pet.weightGrams),
)

@get:StringRes
private val PetSex.labelRes: Int
    get() = when (this) {
        PetSex.MALE -> RDesign.string.design_pet_sex_male
        PetSex.FEMALE -> RDesign.string.design_pet_sex_female
    }

/** Вес в килограммах не точнее десятых, без лишних нулей и с разделителем по локали: «32», «3,5». */
private fun formatWeightKg(weightGrams: Int): String {
    val format = NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = WEIGHT_FRACTION_DIGITS
        roundingMode = RoundingMode.HALF_UP
    }
    return format.format(BigDecimal.valueOf(weightGrams.toLong(), GRAMS_SCALE))
}

/**
 * Строка хозяев в одну строку: «Хозяева: Анна К., Олег П. и ещё 2 [Управлять]». Если имена не помещаются,
 * сокращаются только они, а «и ещё N» и кнопка видны всегда. Пока хозяев нет, вместо имён заглушка.
 */
@Composable
private fun OwnersRow(
    owners: List<UserSummary>,
    viewerRole: PetViewerRole,
    onOwnerClick: (String) -> Unit,
    onOwnersClick: () -> Unit,
) {
    val namedOwners = owners.take(MAX_NAMED_OWNERS)
    val hiddenCount = owners.size - namedOwners.size

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.pet_details_owners_label),
            color = MaterialTheme.extendedColors.unaccentedTextColor,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (owners.isEmpty()) {
            OwnersSkeleton()
        } else {
            Text(
                text = ownerNames(namedOwners, isFollowedByMore = hiddenCount > 0, onOwnerClick = onOwnerClick),
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (hiddenCount > 0) {
            Text(
                text = stringResource(R.string.pet_details_owners_more, hiddenCount),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
            )
        }
        OwnersButton(viewerRole = viewerRole, onClick = onOwnersClick)
    }
}

/**
 * Имена хозяев-ссылками: «Анна К. и Олег П.» или, если дальше идёт «и ещё N», «Анна К., Олег П.».
 */
@Composable
private fun ownerNames(
    owners: List<UserSummary>,
    isFollowedByMore: Boolean,
    onOwnerClick: (String) -> Unit,
): AnnotatedString {
    val separator = stringResource(
        if (isFollowedByMore) R.string.pet_details_owners_separator else R.string.pet_details_owners_last_separator
    )
    val linkStyles = TextLinkStyles(style = SpanStyle(color = MaterialTheme.extendedColors.primaryTextColor))

    return buildAnnotatedString {
        owners.forEachIndexed { index, owner ->
            if (index > 0) append(separator)
            withLink(LinkAnnotation.Clickable(tag = owner.id, styles = linkStyles) { onOwnerClick(owner.id) }) {
                append(formatShortName(owner.firstName, owner.lastName))
            }
        }
    }
}

/** Кнопка хозяев: основной владелец ими управляет, совладелец только смотрит. У чужого питомца кнопки нет. */
@Composable
private fun OwnersButton(viewerRole: PetViewerRole, onClick: () -> Unit) {
    val textRes = when (viewerRole) {
        PetViewerRole.OWNER -> R.string.pet_details_owners_manage
        PetViewerRole.CO_OWNER -> R.string.pet_details_owners_view
        PetViewerRole.OTHER -> return
    }
    TextButton(onClick = onClick) {
        Text(stringResource(textRes))
    }
}

@Composable
private fun OwnersSkeleton() {
    val skeletonAlpha by rememberInfiniteTransition(label = "OwnersSkeleton").animateFloat(
        initialValue = SKELETON_MIN_ALPHA,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SKELETON_PULSE_MILLIS), RepeatMode.Reverse),
        label = "OwnersSkeletonAlpha",
    )
    Box(
        modifier = Modifier
            .width(SkeletonWidth)
            .height(SkeletonHeight)
            .graphicsLayer { alpha = skeletonAlpha }
            .background(MaterialTheme.extendedColors.secondaryBackgroundColor, SkeletonShape),
    )
}
