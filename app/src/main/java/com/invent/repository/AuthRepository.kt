package com.invent.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for handling all authentication-related operations with Firebase.
 * This class is a simple wrapper around FirebaseAuth to be used in ViewModels.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth
) {

    /**
     * Retrieves the currently signed-in user, if any.
     * @return FirebaseUser? The current user or null if no user is signed in.
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Attempts to sign in a user with the given email and password.
     * @return Result<Unit> indicating success or failure.
     */
    suspend fun login(email: String, pass: String): Result<Unit> = try {
        auth.signInWithEmailAndPassword(email, pass).await()
        Result.success(Unit)
    } catch (e: Exception) {
        // Firebase exceptions are specific, but catching a general Exception
        // is robust enough to handle various network or credential errors.
        Result.failure(e)
    }

    /**
     * Creates a new user account with the given email and password.
     * @return Result<Unit> indicating success or failure.
     */
    suspend fun signup(email: String, pass: String): Result<Unit> = try {
        auth.createUserWithEmailAndPassword(email, pass).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Signs out the current user.
     */
    fun logout() {
        auth.signOut()
    }
}