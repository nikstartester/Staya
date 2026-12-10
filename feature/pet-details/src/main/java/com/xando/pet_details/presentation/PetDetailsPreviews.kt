package com.xando.pet_details.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.xando.core.models.pet.PetBreed
import com.xando.core.models.pet.PetDetail
import com.xando.core.models.pet.PetInterest
import com.xando.core.models.pet.PetOwner
import com.xando.core.models.pet.PetOwnerRole
import com.xando.core.models.pet.PetRelation
import com.xando.core.models.pet.PetRelations
import com.xando.core.models.pet.PetSex
import com.xando.core.models.pet.PetStatus
import com.xando.core.models.pet.PetViewerRole
import com.xando.core.models.user.UserSummary
import com.xando.design.ui.theme.StayaTheme

private const val PREVIEW_HEIGHT_DP = 1000

private fun user(id: String, firstName: String, lastName: String) = UserSummary(
    id = id,
    firstName = firstName,
    lastName = lastName,
    login = null,
    photoThumbnailUrl = null,
)

private val nikita = user("u1", "Никита", "Смирнов")
private val anna = user("u2", "Анна", "Козлова")
private val oleg = user("u3", "Олег", "Петров")

private val bruno = PetDetail(
    id = "p1",
    name = "Бруно",
    birthDate = "2025-01-12",
    breed = PetBreed.GOLDEN_RETRIEVER,
    sex = PetSex.MALE,
    weightGrams = 32_000,
    interests = listOf(PetInterest.PLAYING_FETCH, PetInterest.SWIMMING, PetInterest.FOREST_WALKS),
    description = "Любит природу и всех животных на земле! Никого никогда не обидит, даже жучков. " +
        "Обожает играть в мяч и купаться в речках.",
    photoUrl = null,
    photoThumbnailUrl = null,
    status = PetStatus.READY_TO_SOCIALIZE,
    viewerRole = PetViewerRole.OWNER,
    owners = listOf(
        PetOwner(nikita, PetOwnerRole.OWNER),
        PetOwner(anna, PetOwnerRole.CO_OWNER),
        PetOwner(oleg, PetOwnerRole.CO_OWNER),
        PetOwner(user("u4", "Лиза", "Орлова"), PetOwnerRole.INVITED),
    ),
    relations = PetRelations.OwnerView(
        friendsCount = 31,
        notFriendsCount = 4,
        friendsPreview = listOf(anna, oleg, nikita),
        notFriendsPreview = listOf(oleg, anna),
    ),
)

private val murka = PetDetail(
    id = "p2",
    name = "Мурка",
    birthDate = "2024-08-20",
    breed = PetBreed.MIXED_BREED,
    sex = PetSex.FEMALE,
    weightGrams = 15_450,
    interests = listOf(PetInterest.FRISBEE),
    description = "Обожает знакомиться, но сейчас течка — держим дистанцию с кобелями.",
    photoUrl = null,
    photoThumbnailUrl = null,
    status = PetStatus.IN_HEAT,
    viewerRole = PetViewerRole.OTHER,
    owners = listOf(PetOwner(anna, PetOwnerRole.OWNER)),
    relations = PetRelations.OtherView(myRelation = PetRelation.FRIENDS),
)

@Composable
private fun PetDetailsPreview(state: PetDetailsUiState) {
    StayaTheme {
        PetDetailsContent(
            state = state,
            onBackClick = {},
            onEditClick = {},
            onRelationClick = {},
            onRelationsClick = {},
            onOwnerClick = {},
            onOwnersClick = {},
            onRemindersClick = {},
            onAddReminderClick = {},
            onDeleteClick = {},
            onRetryClick = {},
        )
    }
}

@Preview(name = "Владелец", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun OwnerPreview() {
    PetDetailsPreview(PetDetailsUiState(pet = bruno))
}

@Preview(name = "Совладелец", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun CoOwnerPreview() {
    PetDetailsPreview(
        PetDetailsUiState(
            pet = bruno.copy(
                viewerRole = PetViewerRole.CO_OWNER,
                owners = bruno.owners.take(2),
                relations = PetRelations.OwnerView(
                    friendsCount = 0,
                    notFriendsCount = 2,
                    friendsPreview = emptyList(),
                    notFriendsPreview = listOf(oleg, anna),
                ),
            ),
            activeRemindersCount = 3,
        )
    )
}

@Preview(name = "Чужой с отметкой", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun OtherPreview() {
    PetDetailsPreview(PetDetailsUiState(pet = murka, myRelation = PetRelation.FRIENDS))
}

@Preview(name = "Чужой: отметка сохраняется", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun OtherRelationInProgressPreview() {
    PetDetailsPreview(
        PetDetailsUiState(
            pet = murka.copy(relations = PetRelations.OtherView(myRelation = null)),
            myRelation = PetRelation.NOT_FRIENDS,
            relationInProgress = PetRelation.NOT_FRIENDS,
        )
    )
}

@Preview(name = "Хозяева загружаются", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun OwnersLoadingPreview() {
    PetDetailsPreview(
        PetDetailsUiState(
            isRefreshing = true,
            pet = bruno.copy(
                interests = emptyList(),
                description = "",
                owners = emptyList(),
                relations = PetRelations.OwnerView(0, 0, emptyList(), emptyList()),
            ),
        )
    )
}

@Preview(name = "Длинные имена", heightDp = PREVIEW_HEIGHT_DP)
@Composable
private fun LongNamesPreview() {
    PetDetailsPreview(
        PetDetailsUiState(
            pet = bruno.copy(
                name = "Александр Великолепный",
                status = PetStatus.DO_NOT_APPROACH,
                owners = listOf(
                    PetOwner(user("u5", "Александра", "Константинопольская"), PetOwnerRole.OWNER),
                    PetOwner(user("u6", "Константин", "Александров"), PetOwnerRole.CO_OWNER),
                    PetOwner(anna, PetOwnerRole.CO_OWNER),
                    PetOwner(oleg, PetOwnerRole.CO_OWNER),
                ),
            ),
        )
    )
}

@Preview(name = "Загрузка")
@Composable
private fun LoadingPreview() {
    PetDetailsPreview(PetDetailsUiState())
}

@Preview(name = "Ошибка загрузки")
@Composable
private fun LoadErrorPreview() {
    PetDetailsPreview(PetDetailsUiState(isRefreshFailed = true))
}
