package com.xando.pet_details.di

import com.xando.navigation_api.EntryBuilder
import com.xando.pet_details.navigation.petDetailsEntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

/**@SelfDocumented */
@Module
@InstallIn(ActivityRetainedComponent::class)
object PetDetailsNavigationModule {

    /**@SelfDocumented */
    @Provides
    @IntoSet
    fun providePetDetailsEntryBuilder(): EntryBuilder {
        return EntryBuilder { navigationController ->
            petDetailsEntryBuilder(navigationController = navigationController)
        }
    }
}
