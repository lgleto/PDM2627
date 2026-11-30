package upca.example.anylist.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.anylist.repositories.LoginRepository
import upca.example.anylist.repositories.ResultWrapper
import javax.inject.Inject

data class LoginViewState(
    val email: String = "",
    val password: String = "",
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginViewState())
    val uiState : StateFlow<LoginViewState> = _uiState

    fun updateEmail(email : String){
        _uiState.value = _uiState.value.copy(
            email = email
        )
    }

    fun updatePassword(password : String){
        _uiState.value = _uiState.value.copy(
            password = password
        )
    }

    fun login(onSuccess : ()-> Unit){
        if (_uiState.value.email.isEmpty()){
            _uiState.value = _uiState.value.copy(
                error = "preencha o email"
            )
            return
        }
        if (_uiState.value.password.isEmpty()){
            _uiState.value = _uiState.value.copy(
                error = "preencha a password"
            )
            return
        }

        loginRepository.login(_uiState.value.email.trim(), _uiState.value.password.trim()).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    onSuccess()
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message ?: "Authentication failed."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}