package com.codesudoku.lablens.domain.usecase

import com.codesudoku.lablens.data.repository.LabLensRepository
import com.codesudoku.lablens.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllProfilesUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    operator fun invoke(): Flow<List<Profile>> = repository.getAllProfiles()
}

class InsertProfileUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    suspend operator fun invoke(profile: Profile): Long = repository.insertProfile(profile)
}

class DeleteProfileUseCase @Inject constructor(
    private val repository: LabLensRepository
) {
    suspend operator fun invoke(profile: Profile) = repository.deleteProfile(profile)
}

