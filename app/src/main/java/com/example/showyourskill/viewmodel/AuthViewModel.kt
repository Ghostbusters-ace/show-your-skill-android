package com.example.showyourskill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showyourskill.data.repository.AuthRepository
import com.example.showyourskill.data.repository.AuthResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthFormState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val authRepo: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<FirebaseUser?> =
        authRepo.authState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _form = MutableStateFlow(AuthFormState())
    val form: StateFlow<AuthFormState> = _form

    fun updateDisplayName(v: String) { _form.update { it.copy(displayName = v, error = null) } }
    fun updateEmail(v: String)       { _form.update { it.copy(email = v, error = null) } }
    fun updatePassword(v: String)    { _form.update { it.copy(password = v, error = null) } }

    fun signIn() {
        val f = _form.value
        if (!isValidEmail(f.email) || f.password.length < 6) {
            _form.update { it.copy(error = "Email invalide ou mot de passe < 6 caractères") }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(loading = true, error = null) }
            when (val res = authRepo.signIn(f.email, f.password)) {
                is AuthResult.Success -> _form.update { it.copy(loading = false) }
                is AuthResult.Error   -> _form.update { it.copy(loading = false, error = res.message) }
            }
        }
    }

    fun signUp() {
        val f = _form.value
        if (f.displayName.isBlank() || !isValidEmail(f.email) || f.password.length < 6) {
            _form.update { it.copy(error = "Nom, email ou mot de passe invalide") }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(loading = true, error = null) }
            when (val res = authRepo.signUp(f.displayName, f.email, f.password)) {
                is AuthResult.Success -> _form.update { it.copy(loading = false) }
                is AuthResult.Error   -> _form.update { it.copy(loading = false, error = res.message) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch { authRepo.signOut() }
    }

    private fun isValidEmail(email: String) = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
