package com.xando.pet_details.domain

import com.xando.core.models.pet.PetRelation
import com.xando.data.pet.PetRepository
import javax.inject.Inject

/**
 * Сценарий отметки текущего пользователя о чужом питомце: дружат ли с ним его собаки.
 *
 * @param petRepository Репозиторий питомцев.
 */
internal class SetPetRelationUseCase @Inject constructor(private val petRepository: PetRepository) {

    /**
     * Ставит или снимает отметку о питомце.
     *
     * @param petId Идентификатор питомца.
     * @param relation Новая отметка; `null` — снять отметку.
     * @throws com.xando.core.api_models.ApiException Если запрос не удался.
     */
    suspend operator fun invoke(petId: String, relation: PetRelation?) {
        petRepository.setRelation(petId, relation)
    }
}
