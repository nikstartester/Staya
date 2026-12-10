package com.xando.pet_details.domain

import com.xando.data.pet.PetRepository
import javax.inject.Inject

/**
 * Сценарий удаления питомца. Доступно только основному владельцу.
 *
 * @param petRepository Репозиторий питомцев.
 */
internal class DeletePetUseCase @Inject constructor(private val petRepository: PetRepository) {

    /**
     * Удаляет питомца на сервере и из локальной базы.
     *
     * @param petId Идентификатор питомца.
     * @throws com.xando.core.api_models.ApiException Если запрос не удался.
     */
    suspend operator fun invoke(petId: String) {
        petRepository.deletePet(petId)
    }
}
