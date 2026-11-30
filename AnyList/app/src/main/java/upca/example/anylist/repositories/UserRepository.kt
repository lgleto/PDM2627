package upca.example.anylist.repositories

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.anylist.models.User
import javax.inject.Inject

interface UserRepository {
    fun add(userId: String, user: User): Flow<ResultWrapper<Unit>>
    fun fetchUser(userId: String): Flow<ResultWrapper<User>>
}

class UserRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
) : UserRepository {

    override fun add(userId: String, user: User): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .set(user)
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    override fun fetchUser(userId: String): Flow<ResultWrapper<User>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .snapshotFlow()
                .collect { doc ->
                    val user = doc.toObject(User::class.java)
                    if (user != null) {
                        user.id = doc.id
                        emit(ResultWrapper.Success(user))
                    } else {
                        emit(ResultWrapper.Error("User not found"))
                    }
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
