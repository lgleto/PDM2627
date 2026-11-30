package upca.example.anylist.repositories.fakes

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import upca.example.anylist.repositories.LoginRepository
import upca.example.anylist.repositories.ResultWrapper

class FakeLoginRepository : LoginRepository {
    override fun login(email: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        emit(ResultWrapper.Loading())
        if (email.isNotBlank() && password.isNotBlank()) {
            emit(ResultWrapper.Error("Fake login succeeded (preview mode)"))
        } else {
            emit(ResultWrapper.Error("Email and password required"))
        }
    }
}
