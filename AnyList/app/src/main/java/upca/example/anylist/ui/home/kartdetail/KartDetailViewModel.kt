package upca.example.anylist.ui.home.kartdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.anylist.models.Kart
import upca.example.anylist.models.Product
import upca.example.anylist.repositories.KartRepository
import upca.example.anylist.repositories.ProductRepository
import upca.example.anylist.repositories.ResultWrapper
import javax.inject.Inject

data class KartDetailViewState (
    var kart: Kart? = null,
    var products : List<Product> = emptyList(),
    var error : String? = null,
    var isLoading : Boolean = false
)

@HiltViewModel
class KartDetailViewModel @Inject constructor(
    private val kartRepository: KartRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KartDetailViewState())
    val uiState: StateFlow<KartDetailViewState> = _uiState.asStateFlow()

    var kartId : String? = null

    fun fetchKart (kartId:String) {
        this.kartId = kartId

        kartRepository.fetchKart(kartId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        kart = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)

        productRepository.fetchProducts(kartId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        products = result.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun updateProduct(productId: String, checked: Boolean){
        kartId?.let { kId ->
            productRepository.updateProduct(kId, productId, checked).onEach { result ->
                if (result is ResultWrapper.Error) {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
            }.launchIn(viewModelScope)
        }
    }
}
