package com.pratik.learning.familyTree.presentation.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.pratik.learning.familyTree.FamilyTreeApp.Companion.currentUserEmail
import com.pratik.learning.familyTree.FamilyTreeApp.Companion.isAdmin
import com.pratik.learning.familyTree.data.repository.FamilyTreeRepository
import com.pratik.learning.familyTree.navigation.Home
import com.pratik.learning.familyTree.utils.SyncPrefs.getIsDataUpdateRequired
import com.pratik.learning.familyTree.utils.inHindi
import com.pratik.learning.familyTree.utils.logger
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: FamilyTreeRepository,
    @ApplicationContext val context: Context
): BaseViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn


    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState


    init {
        _isLoggedIn.value = getCurrentUser() != null
    }


    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }


    fun validateAndLogin(email: String, password: String) {

        var emailError: String? = null
        var passwordError: String? = null
        var isValid = true

        if (email.isBlank()) {
            emailError = "ईमेल खाली नहीं हो सकता"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "अमान्य ईमेल प्रारूप"
            isValid = false
        }

        if (password.isBlank()) {
            passwordError = "पासवर्ड खाली नहीं हो सकता"
            isValid = false
        } else if (password.length <= 4) {
            passwordError = "पासवर्ड 4 अक्षरों से अधिक होना चाहिए"
            isValid = false
        }

        _uiState.value = _uiState.value.copy(
            emailError = emailError,
            passwordError = passwordError
        )

        if (!isValid) return

        login(email.trim(), password.trim())
    }

    fun clearErrors() {
        _uiState.value = _uiState.value.copy(
            emailError = null,
            passwordError = null,
            loginError = null
        )
    }

    fun login(email: String, password: String) {
        logger("login initiated for email: $email")
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            loginError = null
        )
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                _isLoggedIn.value = it.isSuccessful
                if (it.isSuccessful) {
                    // do nothing move to
                    isAdmin = true
                    currentUserEmail = email
                } else {
                    logger("signInWithEmail:failure: ${it.exception}")
                    _uiState.value = _uiState.value.copy(
                        loginError = "गलत ईमेल या पासवर्ड",
                        isLoading = false
                    )
                }
            }
    }

    fun logOut(navController: NavController) {
        viewModelScope.launch {
            if (!getIsDataUpdateRequired(context)) {
                auth.signOut()
                _isLoggedIn.value = false
                isAdmin = false
                navController.navigate(route = Home)
            } else {
                repository.syncDataToFirebase()
                Toast.makeText(context, "Please save data before logging out", Toast.LENGTH_LONG).show()
            }
        }
    }
}

data class AdminUiState(
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val loginError: String? = null
)