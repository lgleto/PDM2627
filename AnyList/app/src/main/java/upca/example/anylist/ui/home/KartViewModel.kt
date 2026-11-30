package upca.example.anylist.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.anylist.TAG
import upca.example.anylist.models.Kart
import upca.example.anylist.models.User
import upca.example.anylist.repositories.KartRepository
import upca.example.anylist.repositories.ResultWrapper
import javax.inject.Inject


data class KartViewState(
    val karts: List<Kart> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class KartViewModel @Inject constructor(
    val kartRepository: KartRepository
) : ViewModel(){

    private val _uiState = MutableStateFlow(KartViewState())
    val uiState : StateFlow<KartViewState> = _uiState

    fun fetchKarts(){
        kartRepository.fetch().onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resultWrapper.message
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null,
                        karts = resultWrapper.data?:emptyList()
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}