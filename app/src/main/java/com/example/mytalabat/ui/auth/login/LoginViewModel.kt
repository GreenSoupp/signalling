package com.example.mytalabat.ui.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mytalabat.data.model.User
import com.example.mytalabat.data.repository.AuthRepository
import com.example.mytalabat.util.Resource
import com.example.mytalabat.util.ValidationUtil
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<User>>()
    val loginState: LiveData<Resource<User>> = _loginState

    fun login(email: String, password: String) {
        if (!ValidationUtil.isValidEmail(email)) {
            _loginState.value = Resource.Error("Invalid email address")
            return
        }

        if (!ValidationUtil.isValidPassword(password)) {
            _loginState.value = Resource.Error("Password must be at least 6 characters")
            return
        }

        _loginState.value = Resource.Loading()

        viewModelScope.launch {
            val result = authRepository.signIn(email, password)
            _loginState.value = result
        }
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.getCurrentUser() != null
    }
}