package upca.example.anylist.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.anylist.models.User
import javax.inject.Inject

interface LoginRepository {
    fun login(email: String, password: String): Flow<ResultWrapper<FirebaseUser>>
}

class LoginRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : LoginRepository {

    override fun login(email: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                val userDoc = User(
                    name = user.displayName,
                    email = user.email
                )
                db.collection("users")
                    .document(user.uid)
                    .set(userDoc)
                    .await()
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error("User is null"))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Authentication failed"))
        }
    }.flowOn(Dispatchers.IO)
}
