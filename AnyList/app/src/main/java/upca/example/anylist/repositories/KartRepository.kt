package upca.example.anylist.repositories

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.anylist.models.Kart
import javax.inject.Inject

interface KartRepository {
    fun fetch(): Flow<ResultWrapper<List<Kart>>>
    fun add(kart: Kart): Flow<ResultWrapper<Unit>>
    fun fetchKart(kartId: String): Flow<ResultWrapper<Kart>>
}

class KartRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
) : KartRepository {

    override fun fetch(): Flow<ResultWrapper<List<Kart>>> = flow {
        try {
            emit(ResultWrapper.Loading())

            val auth = Firebase.auth
            val currentUser = auth.currentUser

            db.collection("karts")
                .whereArrayContains("userIds", currentUser!!.uid)
                .snapshotFlow()
                .collect { result ->
                    val karts = ArrayList<Kart>()
                    for (doc in result.documents) {
                        val kart = doc.toObject(Kart::class.java)
                        kart?.id = doc.id
                        kart?.let { karts.add(it) }
                    }
                    emit(ResultWrapper.Success(karts.toList()))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun add(kart: Kart): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("karts").add(kart)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun fetchKart(kartId: String): Flow<ResultWrapper<Kart>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("karts")
                .document(kartId)
                .snapshotFlow()
                .collect { doc ->
                    val kart = doc.toObject(Kart::class.java)
                    kart?.id = doc.id
                    if (kart != null) {
                        emit(ResultWrapper.Success(kart))
                    } else {
                        emit(ResultWrapper.Error("Kart not found"))
                    }
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
