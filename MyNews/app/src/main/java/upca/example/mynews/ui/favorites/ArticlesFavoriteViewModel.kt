package upca.example.mynews.ui.favorites

import android.content.Context
import androidx.activity.contextaware.ContextAware
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import upca.example.mynews.helpers.AppDatabase
import upca.example.mynews.models.Article

data class ArticlesFavoriteViewState (
    val articles : List<Article> = arrayListOf(),
    val error : String? = null,
    val isLoading : Boolean = false
)

class ArticlesFavoriteViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ArticlesFavoriteViewState())
    val uiState : StateFlow<ArticlesFavoriteViewState> = _uiState.asStateFlow()

    fun getFavoriteArticles(context: Context){
        viewModelScope.launch (
            Dispatchers.IO
        ){
            val articles = AppDatabase
                .getInstance(context)
                ?.articleDao()
                ?.getFavorites()
            viewModelScope.launch (
                Dispatchers.Main
            ) {
                _uiState.value = _uiState.value.copy(
                    articles = articles ?: emptyList()
                )
            }
        }
    }

}
