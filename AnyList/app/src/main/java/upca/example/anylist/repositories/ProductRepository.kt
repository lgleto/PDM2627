package upca.example.anylist.repositories

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.anylist.models.Product
import javax.inject.Inject

interface ProductRepository {
    fun fetchProducts(kartId: String): Flow<ResultWrapper<List<Product>>>
    fun fetchProduct(kartId: String, productId: String): Flow<ResultWrapper<Product>>
    fun addProduct(kartId: String, product: Product, productId: String? = null): Flow<ResultWrapper<Unit>>
    fun updateProduct(kartId: String, productId: String, checked: Boolean): Flow<ResultWrapper<Unit>>
}

class ProductRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
) : ProductRepository {

    override fun fetchProducts(kartId: String): Flow<ResultWrapper<List<Product>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("karts")
                .document(kartId)
                .collection("products")
                .snapshotFlow()
                .collect { result ->
                    val products = ArrayList<Product>()
                    for (doc in result.documents) {
                        val product = doc.toObject(Product::class.java)
                        product?.id = doc.id
                        product?.let { products.add(it) }
                    }
                    emit(ResultWrapper.Success(products.toList()))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun fetchProduct(kartId: String, productId: String): Flow<ResultWrapper<Product>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val doc = db.collection("karts")
                .document(kartId)
                .collection("products")
                .document(productId)
                .get()
                .await()

            val product = doc.toObject(Product::class.java)
            if (product != null) {
                product.id = doc.id
                emit(ResultWrapper.Success(product))
            } else {
                emit(ResultWrapper.Error("Product not found"))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun addProduct(kartId: String, product: Product, productId: String?): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val collection = db.collection("karts")
                .document(kartId)
                .collection("products")

            if (productId != null) {
                collection.document(productId).set(product).await()
            } else {
                collection.add(product).await()
            }
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun updateProduct(kartId: String, productId: String, checked: Boolean): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("karts")
                .document(kartId)
                .collection("products")
                .document(productId)
                .update("checked", checked)
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
