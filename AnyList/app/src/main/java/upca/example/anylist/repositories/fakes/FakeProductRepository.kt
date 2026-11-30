package upca.example.anylist.repositories.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import upca.example.anylist.models.Product
import upca.example.anylist.repositories.ProductRepository
import upca.example.anylist.repositories.ResultWrapper

class FakeProductRepository : ProductRepository {

    private val products = MutableStateFlow<Map<String, List<Product>>>(
        mapOf(
            "1" to listOf(
                Product(id = "p1", name = "Milk", quantity = 2.0, checked = false),
                Product(id = "p2", name = "Bread", quantity = 1.0, checked = true)
            )
        )
    )

    override fun fetchProducts(kartId: String): Flow<ResultWrapper<List<Product>>> =
        products.map { map -> ResultWrapper.Success(map[kartId] ?: emptyList()) }

    override fun fetchProduct(kartId: String, productId: String): Flow<ResultWrapper<Product>> =
        products.map { map ->
            val product = map[kartId]?.find { it.id == productId }
            if (product != null) {
                ResultWrapper.Success(product)
            } else {
                ResultWrapper.Error("Product not found")
            }
        }

    override fun addProduct(
        kartId: String,
        product: Product,
        productId: String?
    ): Flow<ResultWrapper<Unit>> = flow {
        val currentList = products.value[kartId] ?: emptyList()
        val updatedList = if (productId != null) {
            currentList.map { if (it.id == productId) product.copy(id = productId) else it }
        } else {
            currentList + product.copy(id = "p${currentList.size + 1}")
        }
        products.value = products.value + (kartId to updatedList)
        emit(ResultWrapper.Success(Unit))
    }

    override fun updateProduct(
        kartId: String,
        productId: String,
        checked: Boolean
    ): Flow<ResultWrapper<Unit>> = flow {
        val currentList = products.value[kartId] ?: emptyList()
        val updatedList = currentList.map {
            if (it.id == productId) it.copy(checked = checked) else it
        }
        products.value = products.value + (kartId to updatedList)
        emit(ResultWrapper.Success(Unit))
    }
}
