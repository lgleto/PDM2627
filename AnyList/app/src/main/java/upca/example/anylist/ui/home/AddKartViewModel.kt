package upca.example.anylist.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.anylist.models.Kart
import upca.example.anylist.repositories.KartRepository
import upca.example.anylist.repositories.ResultWrapper
import javax.inject.Inject

data class AddKartViewState (
    var kartName : String = "",
    var error : String? = null,
    var isLoading : Boolean = false
)

@HiltViewModel
class AddKartViewModel @Inject constructor(
    private val kartRepository: KartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddKartViewState())
    val uiState: StateFlow<AddKartViewState> = _uiState.asStateFlow()

    fun editKartName(name: String){
        _uiState.value = _uiState.value.copy(
            kartName = name)
    }

    fun addKart () {
        val currentUser = Firebase.auth.currentUser
        val kart = Kart(
            name = _uiState.value.kartName,
            userIds = arrayListOf<String>(currentUser!!.uid)
        )

        kartRepository.add(kart).onEach { resultWrapper ->
            when (resultWrapper) {
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resultWrapper.message
                    )
                }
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
                }
            }
        }.launchIn(viewModelScope)
    }
}
