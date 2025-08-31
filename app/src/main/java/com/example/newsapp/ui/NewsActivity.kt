//package com.example.newsapp.ui
//
//import android.annotation.SuppressLint
//import android.app.Application
//import android.content.Context
//import android.net.ConnectivityManager
//import android.net.NetworkCapabilities
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.viewModelScope
//import com.example.newsapp.models.Article
//import com.example.newsapp.models.NewsResponse
//import com.example.newsapp.repository.NewsRepository
//import com.example.newsapp.util.Resource
//import kotlinx.coroutines.launch
//import okio.IOException
//import retrofit2.Response
//
//class NewsViewModel(
//    application: Application,
//    private val newsRepository: NewsRepository
//) : AndroidViewModel(application) {
//
//    val headlines: MutableLiveData<Resource<NewsResponse>> = MutableLiveData()
//    var headlinesPage = 1
//    var headLinesResponse: NewsResponse? = null
//
//    val searchNews: MutableLiveData<Resource<NewsResponse>> = MutableLiveData()
//    var searchNewsPage = 1
//    var searchNewsResponse: NewsResponse? = null
//    var newSearchQuery: String? = null
//    var oldSearchQuery: String? = null
//
//    init {
//        getHeadlines("us")
//    }
//
//    fun getHeadlines(countryCode: String) = viewModelScope.launch {
//        headlinesInternet(countryCode)
//    }
//
//    fun searchNews(searchQuery: String) = viewModelScope.launch {
//        searchNewsInternet(searchQuery)
//    }
//
//    fun handleHeadlinesResponse(response: Response<NewsResponse>): Resource<NewsResponse> {
//        if (response.isSuccessful) {
//            response.body()?.let { resultResponse ->
//                headlinesPage++
//                if (headLinesResponse == null) {
//                    headLinesResponse = resultResponse
//                } else {
//                    val oldArticles = headLinesResponse?.articles
//                    val newsArticles = resultResponse.articles
//                    oldArticles?.addAll(newsArticles)
//                }
//                return Resource.Success(headLinesResponse ?: resultResponse)
//            }
//        }
//        return Resource.Error(response.message())
//    }
//
//    // Make sure this function exists, since you use it:
//    fun handleSearchNewsResponse(response: Response<NewsResponse>): Resource<NewsResponse> {
//        if (response.isSuccessful) {
//            response.body()?.let { resultResponse ->
//                searchNewsPage++
//                if (searchNewsResponse == null) {
//                    searchNewsResponse = resultResponse
//                } else {
//                    val oldArticles = searchNewsResponse?.articles
//                    val newArticles = resultResponse.articles
//                    oldArticles?.addAll(newArticles)
//                }
//                return Resource.Success(searchNewsResponse ?: resultResponse)
//            }
//        }
//        return Resource.Error(response.message())
//    }
//
//    fun addToFavourites(article: Article) = viewModelScope.launch {
//        newsRepository.upsert(article)
//    }
//
//    fun getFavouriteNews() = newsRepository.getFavouriteNews()
//
//    fun deleteArticle(article: Article) = viewModelScope.launch {
//        newsRepository.deleteArticle(article)
//    }
//
//    @SuppressLint("ServiceCast")
//    fun internetConnection(context: Context): Boolean {
//        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
//        return connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)?.run {
//            hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
//                    hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
//                    hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
//        } ?: false
//    }
//
//    private suspend fun headlinesInternet(countryCode: String) {
//        headlines.postValue(Resource.Loading())
//        try {
//            if (internetConnection(getApplication())) {
//                val response = newsRepository.getHeadLines(countryCode, headlinesPage)
//                headlines.postValue(handleHeadlinesResponse(response))
//            } else {
//                headlines.postValue(Resource.Error("No internet connection"))
//            }
//        } catch (t: Throwable) {
//            when (t) {
//                is IOException -> headlines.postValue(Resource.Error("Unable to connect"))
//                else -> headlines.postValue(Resource.Error("No signal"))
//            }
//        }
//    }
//
//    private suspend fun searchNewsInternet(searchQuery: String) {
//        newSearchQuery = searchQuery
//        searchNews.postValue(Resource.Loading())
//        try {
//            if (internetConnection(getApplication())) {
//                val response = newsRepository.searchNews(searchQuery, searchNewsPage)
//                searchNews.postValue(handleSearchNewsResponse(response))
//            } else {
//                searchNews.postValue(Resource.Error("No internet connection"))
//            }
//        } catch (t: Throwable) {
//            when (t) {
//                is IOException -> searchNews.postValue(Resource.Error("Unable to connect"))
//                else -> searchNews.postValue(Resource.Error("No signal"))
//            }
//        }
//    }
//}


package com.example.newsapp.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.newsapp.db.ArticleDatabase
import com.example.newsapp.repository.NewsRepository
import com.example.newsprojectpractice.R
import com.example.newsprojectpractice.databinding.ActivityNewsBinding

class NewsActivity : AppCompatActivity() {

    lateinit var newsViewModel: NewsViewModel
    lateinit var binding: ActivityNewsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize binding
        binding = ActivityNewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup edge-to-edge UI for supported versions
        enableEdgeToEdge()

        // Initialize repository and ViewModel
        val newsRepository = NewsRepository(ArticleDatabase.getDatabase(this))
        val viewModelProviderFactory = NewsViewModelProviderFactory(application, newsRepository)
        newsViewModel = ViewModelProvider(this, viewModelProviderFactory).get(NewsViewModel::class.java)

        // Setup navigation with Bottom Navigation
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.newsNavHostFragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigationView.setupWithNavController(navController)
    }
}

