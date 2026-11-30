package upca.example.myshoppinglist.ui.home.kart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.anylist.models.Product
import upca.example.anylist.repositories.ProductRepository
import upca.example.anylist.repositories.ResultWrapper
import javax.inject.Inject

data class AddProductViewState (
    var productName : String = "",
    var productQuantity : Double = 0.0,
    var error : String? = null,
    var isLoading : Boolean = false
)

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddProductViewState())
    val uiState: StateFlow<AddProductViewState> = _uiState.asStateFlow()

    fun editProductName(name: String){
        _uiState.value = _uiState.value.copy(
            productName = name)
    }

    fun editProductQuantity(value: Double){
        _uiState.value = _uiState.value.copy(
            productQuantity = value)
    }

    fun fetchProduct(kartId: String, productId: String) {
        productRepository.fetchProduct(kartId, productId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is ResultWrapper.Success -> {
                    val product = result.data
                    _uiState.value = _uiState.value.copy(
                        productName = product?.name ?: "",
                        productQuantity = product?.quantity ?: 0.0,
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

    fun addProduct (kartId : String, productId: String? = null) {
        val product = Product(
            name = _uiState.value.productName,
            quantity = _uiState.value.productQuantity,
            checked = false
        )

        productRepository.addProduct(kartId, product, productId).onEach { result ->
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
}
