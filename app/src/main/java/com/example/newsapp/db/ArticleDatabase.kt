/**package com.example.newsapp.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import com.example.newsapp.models.Article

@Database(
    entities = [Article::class],
    version = 1

)
@TypeConverter(Converters::class)
abstract class ArticleDatabase :RoomDatabase(){
    abstract fun getArticleDao():ArticleDAO
    companion object{
    @Volatile
    private var instance: ArticleDatabase?=null
    private val LOCK = Any()
    operator fun invoke(context: Context)= instance ?: synchronized(LOCK){
        instance?:createDatabase(context.also{
            instance=it
        })
    }
        private fun createDatabase(context: Context)=
            Room.databaseBuilder(context.applicationContext,ArticleDatabase::class.java,
                "article_db.db").build()
}
}**/
package com.example.newsapp.db

import android.content.Context
import androidx.room.*
import com.example.newsapp.models.Article

@Database(
    entities = [Article::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ArticleDatabase : RoomDatabase() {

    abstract fun getArticleDao(): ArticleDao

    companion object {
        @Volatile
        private var instance: ArticleDatabase? = null

        fun getDatabase(context: Context): ArticleDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArticleDatabase::class.java,
                    "article_db"
                ).build().also { instance = it }
            }
        }
    }
}
