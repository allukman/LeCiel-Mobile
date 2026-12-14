package com.leciel.design.core.data.model.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSessionTest {
    @Test
    fun guestSessionHasNoUserId() {
        val session: AuthSession = AuthSession.Guest
        assertFalse(session.isSignedIn)
        assertNull(session.currentUserId)
    }

    @Test
    fun signedInSessionExposesUserId() {
        val user = AuthUser(id = "u-123", displayName = "Clara Wijaya", email = "clara@gmail.com")
        val session: AuthSession = AuthSession.SignedIn(user)
        assertTrue(session.isSignedIn)
        assertEquals("u-123", session.currentUserId)
    }
}
