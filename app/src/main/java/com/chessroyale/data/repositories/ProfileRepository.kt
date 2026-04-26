package com.chessroyale.data.repositories

import com.chessroyale.api.ChessRoyaleApi
import com.chessroyale.data.models.ProfileDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ProfileRepository — загрузка и обновление профиля с FastAPI backend.
 * Singleton, инжектируется в ProfileViewModel.
 */
@Singleton
class ProfileRepository @Inject constructor(
    private val api: ChessRoyaleApi
) {
    suspend fun getProfile(userId: String): Result<ProfileDto> = withContext(Dispatchers.IO) {
        runCatching { api.getProfile(userId) }
    }

    suspend fun updateProfile(userId: String, dto: ProfileDto): Result<ProfileDto> = withContext(Dispatchers.IO) {
        runCatching { api.updateProfile(userId, dto) }
    }
}
