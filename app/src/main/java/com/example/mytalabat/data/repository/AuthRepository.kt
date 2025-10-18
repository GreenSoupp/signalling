package com.example.mytalabat.data.repository

import com.example.mytalabat.data.model.User
import com.example.mytalabat.data.remote.FirebaseDataSource
import com.example.mytalabat.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val dataSource: FirebaseDataSource) {

    suspend fun signIn(email: String, password: String): Resource<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = dataSource.signIn(email, password)
                Resource.Success(user)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Login failed")
            }
        }
    }

    suspend fun signUp(email: String, password: String): Resource<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = dataSource.signUp(email, password)
                Resource.Success(user)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun getCurrentUser() = dataSource.getCurrentUser()

    fun signOut() = dataSource.signOut()
}
