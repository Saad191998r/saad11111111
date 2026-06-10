package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataRepository
import com.example.data.models.AccountType
import com.example.data.models.UserApp
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepository = DataRepository(application)
    
    private val _user = MutableStateFlow<UserApp?>(null)
    val user: StateFlow<UserApp?> = _user

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            _isLoading.value = true
            // In a real app, we'd check Firebase Auth here.
            // For now, since Firebase might be failing, we'll try to find a "mock" or "cached" user
            // but the most reliable way to stay functional is to have a mock sign in button
            // unless we have persistent local auth state.
            
            // Let's just default to null for now, relying on explicit sign in or mock sign in.
            _isLoading.value = false
        }
    }

    fun handleSignInSuccess(firebaseUser: FirebaseUser, selectedType: AccountType = AccountType.NONE) {
        viewModelScope.launch {
            _isLoading.value = true
            val userApp = dataRepository.getUser(firebaseUser.uid)
            if (userApp == null) {
                val newUser = UserApp(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    displayName = firebaseUser.displayName ?: "",
                    photoUrl = firebaseUser.photoUrl?.toString() ?: "",
                    accountType = if (selectedType != AccountType.NONE) selectedType else AccountType.NONE
                )
                dataRepository.saveUser(newUser)
                _user.value = newUser
            } else {
                // If user exists but has no type, and one was selected at login, update it
                if (userApp.accountType == AccountType.NONE && selectedType != AccountType.NONE) {
                    val updatedUser = userApp.copy(accountType = selectedType)
                    dataRepository.updateAccountType(updatedUser.uid, selectedType)
                    _user.value = updatedUser
                } else {
                    _user.value = userApp
                }
            }
            _isLoading.value = false
        }
    }

    fun setAccountType(type: AccountType) {
        val current = _user.value ?: return
        viewModelScope.launch {
            dataRepository.updateAccountType(current.uid, type)
            _user.value = current.copy(accountType = type)
        }
    }

    fun signOut() {
        // Implementation for sign out
        _user.value = null
    }

    fun signInWithGoogle(idToken: String, selectedType: AccountType = AccountType.NONE) {
        viewModelScope.launch {
            _isLoading.value = true
            val firebaseUser = dataRepository.signInWithGoogle(idToken)
            if (firebaseUser != null) {
                handleSignInSuccess(firebaseUser, selectedType)
            } else {
                _isLoading.value = false
            }
        }
    }

    fun onMockSignIn(type: AccountType = AccountType.NONE) {
        viewModelScope.launch {
            val mockUser = UserApp(
                uid = "mock_uid_123",
                email = "mock@example.com",
                displayName = "المستخدم التجريبي",
                accountType = AccountType.NONE
            )
            _user.value = mockUser
        }
    }
}
