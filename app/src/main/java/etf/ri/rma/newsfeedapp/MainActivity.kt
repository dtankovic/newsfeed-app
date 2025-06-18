package etf.ri.rma.newsfeedapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import etf.ri.rma.newsfeedapp.data.local.NewsDatabase
import etf.ri.rma.newsfeedapp.data.network.ImageDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.data.network.api.ImageApiService
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.screen.FilterScreen
import etf.ri.rma.newsfeedapp.screen.NewsDetailsScreen
import etf.ri.rma.newsfeedapp.screen.NewsFeedScreen
import etf.ri.rma.newsfeedapp.ui.theme.NewsFeedAppTheme
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Configure HTTP client with logging
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        // 2. Initialize Retrofit with your API base URL
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.thenewsapi.com/v1/")
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // 3. Initialize your DAOs with the API services
        NewsDAO.setApiService(retrofit.create(NewsApiService::class.java))
        ImageDAO.setApiService(retrofit.create(ImageApiService::class.java))

        // 4. Initialize Room database
        val database = Room.databaseBuilder(
            applicationContext,
            NewsDatabase::class.java,
            "news-db"
        )
            .fallbackToDestructiveMigration()  // Dodaj ovo
            .build()

        val savedNewsDAO = database.savedNewsDAO()

        // 5. Set up Compose navigation
        setContent {
            NewsFeedAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "feed"
                    ) {
                        composable("feed") {
                            NewsFeedScreen(
                                dao = savedNewsDAO,
                                navController = navController
                            )
                        }

                        composable("filters") {
                            FilterScreen(navController = navController)
                        }

                        composable(
                            route = "details/{id}",
                            arguments = listOf(
                                navArgument("id") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            NewsDetailsScreen(
                                navController = navController,
                                id = id,
                                dao = savedNewsDAO
                            )
                        }
                    }
                }
            }
        }
    }
}