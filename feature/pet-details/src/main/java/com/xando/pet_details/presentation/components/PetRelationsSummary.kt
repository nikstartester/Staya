package com.xando.pet_details.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.xando.core.models.pet.PetRelation
import com.xando.core.models.pet.PetRelations
import com.xando.core.models.user.UserSummary
import com.xando.design.ui.theme.extendedColors
import com.xando.design.utils.joinWithDot
import com.xando.feature.pet_details.R
import com.xando.core.design.R as RDesign

/** Высота строки: аватарки 28dp с просветом до соседней строки, и в строку удобно попасть пальцем. */
private val RowMinHeight = 40.dp
private val AvatarSize = 28.dp
private val AvatarOverlap = 8.dp
private val AvatarBorderWidth = 2.dp
private val AvatarPlaceholderIconSize = 14.dp
private const val MAX_AVATARS = 3

/**
 * Сводка отметок о своём питомце: сколько пользователей с ним дружит и сколько не дружит, с аватарками
 * нескольких из них. Строка с нулём не показывается.
 *
 * @param relations Сводка отметок.
 * @param onClick Обработчик нажатия на строку отметки.
 */
@Composable
internal fun PetRelationsSummary(
    relations: PetRelations.OwnerView,
    onClick: (PetRelation) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (relations.friendsCount > 0) {
            RelationSummaryRow(
                label = stringResource(R.string.pet_details_friends_count_label),
                count = relations.friendsCount,
                users = relations.friendsPreview,
                relation = PetRelation.FRIENDS,
                onClick = onClick,
            )
        }
        if (relations.notFriendsCount > 0) {
            RelationSummaryRow(
                label = stringResource(R.string.pet_details_not_friends_count_label),
                count = relations.notFriendsCount,
                users = relations.notFriendsPreview,
                relation = PetRelation.NOT_FRIENDS,
                onClick = onClick,
            )
        }
    }
}

/** Есть ли в сводке хоть одна отметка — то есть будет ли [PetRelationsSummary] что-то показывать. */
internal val PetRelations.OwnerView.hasRelations: Boolean
    get() = friendsCount > 0 || notFriendsCount > 0

@Composable
private fun RelationSummaryRow(
    label: String,
    count: Int,
    users: List<UserSummary>,
    relation: PetRelation,
    onClick: (PetRelation) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .clip(MaterialTheme.shapes.small)
            .clickable { onClick(relation) },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (users.isNotEmpty()) {
            AvatarStack(users.take(MAX_AVATARS))
        }
        Text(
            text = joinWithDot(label, count.toString()),
            color = relation.color,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun AvatarStack(users: List<UserSummary>) {
    Row(horizontalArrangement = Arrangement.spacedBy(-AvatarOverlap)) {
        users.forEach { user ->
            Avatar(user.photoThumbnailUrl)
        }
    }
}

/**
 * Круглая аватарка с обводкой цвета фона: так соседние аватарки внахлёст не сливаются. Обводка — это
 * подложка под фото, а не рамка поверх него: у рамки и фото совпал бы внешний край, и сглаженные пиксели
 * фото торчали бы тёмной каймой снаружи.
 */
@Composable
private fun Avatar(photoUrl: String?) {
    Box(
        modifier = Modifier
            .size(AvatarSize)
            .background(MaterialTheme.colorScheme.background, CircleShape)
            .padding(AvatarBorderWidth)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                painter = painterResource(RDesign.drawable.design_ic_pets_24px),
                contentDescription = null,
                modifier = Modifier.size(AvatarPlaceholderIconSize),
                tint = MaterialTheme.extendedColors.unaccentedIconColor,
            )
        }
    }
}
