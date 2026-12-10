package com.xando.pet_details.domain

import com.xando.core.models.pet.PetDetail
import com.xando.data.pet.PetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Сценарий получения карточки питомца: карточка из локальной базы и её обновление с сервера.
 *
 * @param petRepository Репозиторий питомцев.
 */
internal class GetPetDetailsUseCase @Inject constructor(private val petRepository: PetRepository) {

    /**
     * Карточка питомца из локальной базы; `null`, пока её там нет. Актуализируется через [refresh].
     *
     * @param petId Идентификатор питомца.
     */
    operator fun invoke(petId: String): Flow<PetDetail?> {
        return petRepository.observePet(petId)
    }

    /**
     * Обновляет карточку питомца с сервера; новая карточка придёт через [invoke]. Если питомца на сервере
     * нет, он удаляется и из локальной базы.
     *
     * @param petId Идентификатор питомца.
     * @throws com.xando.core.api_models.ApiException Если запрос не удался.
     */
    suspend fun refresh(petId: String) {
        petRepository.refreshPet(petId)
    }
}
