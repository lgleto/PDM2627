package upca.example.mynews.models

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import org.json.JSONObject
import upca.example.mynews.toServerDate
import java.util.Date

@Entity
class Article (
    var title : String? = null,
    var description : String? = null,
    @PrimaryKey
    var url : String = "",
    var urlToImage : String? = null,
    var publishedAt : Date? = null,
    var isFavorite : Boolean = false
){
    companion object {
        fun fromJson(articleJson: JSONObject) : Article{
            return Article(
                title = articleJson.getString("title"),
                description = articleJson.getString("description"),
                url = articleJson.getString("url"),
                urlToImage = articleJson.getString("urlToImage"),
                publishedAt = articleJson.getString("publishedAt").toServerDate()
            )
        }
    }
}

@Dao
interface ArticleDao {
    @Query("SELECT * FROM article")
    suspend fun getAll(): List<Article>

    @Query("SELECT * FROM article WHERE isFavorite = 1")
    suspend fun getFavorites(): List<Article>

    @Query("SELECT * FROM article WHERE url=:url")
    suspend fun getByUrl(url: String): Article?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: Article)

    @Delete
    suspend fun delete(article: Article)
}

