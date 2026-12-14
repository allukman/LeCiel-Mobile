package com.leciel.design.core.data.repository

import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.auth.AuthUser
import com.leciel.design.core.data.source.local.AppDataStore
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<AuthSession>
    suspend fun signInWithGoogle(): Result<AuthUser>
    suspend fun signOut()
}

/**
 * Local session adapter for mobile-first development before Supabase Auth + Credential Manager
 * is wired. Swapping to SupabaseAuthRepository only requires changing AuthDataModule binding.
 */
class LocalAuthRepository @Inject constructor(
    private val dataStore: AppDataStore
) : AuthRepository {
    override val session: Flow<AuthSession> = dataStore.authSession

    override suspend fun signInWithGoogle(): Result<AuthUser> = try {
        val user = AuthUser(
            id = DEFAULT_USER_ID,
            displayName = DEFAULT_USER_NAME,
            email = DEFAULT_USER_EMAIL
        )
        dataStore.saveSignedInUser(user)
        Result.success(user)
    } catch (error: IOException) {
        Result.failure(error)
    }

    override suspend fun signOut() {
        dataStore.clearSignedInUser()
    }

    companion object {
        const val DEFAULT_USER_ID = "google-clara-wijaya"
        const val DEFAULT_USER_NAME = "Clara Wijaya"
        const val DEFAULT_USER_EMAIL = "clara.wijaya@gmail.com"
    }
}
