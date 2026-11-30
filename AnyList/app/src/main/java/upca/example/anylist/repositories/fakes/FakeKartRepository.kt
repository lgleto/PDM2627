package upca.example.anylist.repositories.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import upca.example.anylist.models.Kart
import upca.example.anylist.repositories.KartRepository
import upca.example.anylist.repositories.ResultWrapper

class FakeKartRepository : KartRepository {

    private val karts = MutableStateFlow<List<Kart>>(
        listOf(
            Kart(id = "1", name = "Supermarket", userIds = arrayListOf("user1")),
            Kart(id = "2", name = "Pharmacy", userIds = arrayListOf("user1"))
        )
    )

    override fun fetch(): Flow<ResultWrapper<List<Kart>>> =
        karts.map { ResultWrapper.Success(it) }

    override fun add(kart: Kart): Flow<ResultWrapper<Unit>> = flow {
        val newKart = kart.copy(id = (karts.value.size + 1).toString())
        karts.value = karts.value + newKart
        emit(ResultWrapper.Success(Unit))
    }

    override fun fetchKart(kartId: String): Flow<ResultWrapper<Kart>> =
        karts.map { list ->
            val kart = list.find { it.id == kartId }
            if (kart != null) {
                ResultWrapper.Success(kart)
            } else {
                ResultWrapper.Error("Kart not found")
            }
        }
}
