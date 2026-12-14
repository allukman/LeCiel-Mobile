package com.leciel.design.core.data.model.auth

data class AuthUser(
    val id: String,
    val displayName: String,
    val email: String
)

sealed interface AuthSession {
    data object Guest : AuthSession
    data class SignedIn(val user: AuthUser) : AuthSession

    val isSignedIn: Boolean
        get() = this is SignedIn

    val currentUserId: String?
        get() = (this as? SignedIn)?.user?.id
}
