package upca.example.anylist.repositories.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import upca.example.anylist.models.User
import upca.example.anylist.repositories.ResultWrapper
import upca.example.anylist.repositories.UserRepository

class FakeUserRepository : UserRepository {

    private val users = MutableStateFlow<Map<String, User>>(emptyMap())

    override fun add(userId: String, user: User): Flow<ResultWrapper<Unit>> = flow {
        users.value = users.value + (userId to user.copy(id = userId))
        emit(ResultWrapper.Success(Unit))
    }

    override fun fetchUser(userId: String): Flow<ResultWrapper<User>> =
        users.map { map ->
            val user = map[userId]
            if (user != null) {
                ResultWrapper.Success(user)
            } else {
                ResultWrapper.Error("User not found")
            }
        }
}
