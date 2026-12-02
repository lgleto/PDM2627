package upca.example.mynews.helpers

import android.content.Context
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import upca.example.mynews.models.Article
import upca.example.mynews.models.ArticleDao
import upca.example.mynews.models.Converters

@Database(entities = [Article::class], version = 1)
@ColumnTypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun articleDao(): ArticleDao

    companion object {

        @Volatile
        private var INSTANCE : AppDatabase? = null

        fun getInstance(context : Context) : AppDatabase? {
            if (INSTANCE == null) {
                synchronized(AppDatabase::class) {
                    INSTANCE =
                        Room.databaseBuilder<AppDatabase>(context,
                            "database-my-news"
                        )
                            .setDriver(AndroidSQLiteDriver())
                            .build()
                }
            }
            return INSTANCE
        }
    }



}