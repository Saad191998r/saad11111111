package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataRepository
import com.example.data.models.AccountType
import com.example.data.models.UserApp
import com.example.ui.utils.SubscriptionUtils
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepository = DataRepository(application)
    
    private val _user = MutableStateFlow<UserApp?>(null)
    val user: StateFlow<UserApp?> = _user

    val isSubscriptionActive: StateFlow<Boolean> = _user.map { user ->
        user != null && user.isSubscribed && (user.subscriptionExpiry == null || SubscriptionUtils.isSubscriptionActive(user.subscriptionExpiry))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            _isLoading.value = true
            val firebaseUser = dataRepository.getCurrentFirebaseUser()
            if (firebaseUser != null) {
                val userApp = dataRepository.getUser(firebaseUser.uid)
                if (userApp != null) {
                    _user.value = userApp
                }
                // Observe changes
                viewModelScope.launch {
                    dataRepository.getUserFlow(firebaseUser.uid).collect { updatedUser ->
                        if (updatedUser != null) {
                            _user.value = updatedUser
                        } else {
                            signOut()
                        }
                    }
                }
            } else {
                _user.value = null
            }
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
                if (selectedType != AccountType.NONE && userApp.accountType != selectedType) {
                    val updatedUser = userApp.copy(accountType = selectedType)
                    dataRepository.updateAccountType(updatedUser.uid, selectedType)
                    _user.value = updatedUser
                } else {
                    _user.value = userApp
                }
            }
            // Observe changes while preventing stale cached document snapshot from reverting intended type
            viewModelScope.launch {
                dataRepository.getUserFlow(firebaseUser.uid).collect { updatedUser ->
                    if (updatedUser != null) {
                        val current = _user.value
                        if (current != null && current.uid == updatedUser.uid && current.accountType != updatedUser.accountType) {
                            // Ignore stale cached/listener value that doesn't match the selected login/session type
                        } else {
                            _user.value = updatedUser
                        }
                    } else {
                        signOut()
                    }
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
        viewModelScope.launch {
            dataRepository.signOut()
            _user.value = null
        }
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
                accountType = type
            )
            dataRepository.saveUser(mockUser)
            _user.value = mockUser
            // Observe changes
            viewModelScope.launch {
                dataRepository.getUserFlow(mockUser.uid).collect { updatedUser ->
                    if (updatedUser != null) {
                        _user.value = updatedUser
                    }
                }
            }
        }
    }
}
