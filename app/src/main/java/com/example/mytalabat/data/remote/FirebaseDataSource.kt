package com.example.mytalabat.data.remote

import android.util.Log
import com.example.mytalabat.data.model.User
import com.example.mytalabat.data.model.UserProfile
import com.example.mytalabat.util.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseDataSource {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Use the Europe database URL
    private val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance("https://mytalabat2-default-rtdb.europe-west1.firebasedatabase.app")
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun signIn(email: String, password: String): User {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("Authentication failed")
        return User(firebaseUser.uid, firebaseUser.email ?: "")
    }

    suspend fun signUp(email: String, password: String): User {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("Registration failed")
        return User(firebaseUser.uid, firebaseUser.email ?: "")
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        Log.d("FirebaseDataSource", "Saving profile: $profile")
        database.getReference(Constants.PROFILES_REF)
            .child(profile.uid)
            .setValue(profile.toMap())
            .await()
        Log.d("FirebaseDataSource", "Profile saved successfully")
    }

    suspend fun getUserProfile(uid: String): UserProfile? = suspendCancellableCoroutine { continuation ->
        val ref = database.getReference(Constants.PROFILES_REF).child(uid)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("FirebaseDataSource", "Snapshot exists: ${snapshot.exists()}")
                Log.d("FirebaseDataSource", "Snapshot value: ${snapshot.value}")

                val profile = snapshot.getValue(UserProfile::class.java)
                Log.d("FirebaseDataSource", "Parsed profile: $profile")

                if (continuation.isActive) {
                    continuation.resume(profile)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseDataSource", "Database error: ${error.message}")
                if (continuation.isActive) {
                    continuation.resumeWithException(error.toException())
                }
            }
        }

        ref.addListenerForSingleValueEvent(listener)

        continuation.invokeOnCancellation {
            ref.removeEventListener(listener)
        }
    }

    suspend fun updateUserProfile(uid: String, updates: Map<String, Any>) {
        database.getReference(Constants.PROFILES_REF)
            .child(uid)
            .updateChildren(updates)
            .await()
    }

    fun signOut() {
        auth.signOut()
    }
}
