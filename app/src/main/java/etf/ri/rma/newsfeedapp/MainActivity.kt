// File: etf/ri/rma/newsfeedapp/MainActivity.kt

package etf.ri.rma.newsfeedapp

import NewsDetailsScreen
import NewsFeedScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import etf.ri.rma.newsfeedapp.data.NewsDAO
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.screen.FilterScreen
import etf.ri.rma.newsfeedapp.model.FiltersState
import etf.ri.rma.newsfeedapp.ui.theme.NewsFeedAppTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Inicijalizacija Retrofit-a i postavljanje apiService u NewsDAO
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.thenewsapi.com/v1/") // Zamijeni ako koristiš drugi API
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val newsApiService = retrofit.create(NewsApiService::class.java)
        NewsDAO.setApiService(newsApiService)

        setContent {
            NewsFeedAppTheme {
                val navController = rememberNavController()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(navController = navController, startDestination = "/") {
                        composable("/") { backStackEntry ->
                            val filters = backStackEntry.savedStateHandle.get<FiltersState>("filters")
                            val selectedCategory = backStackEntry.savedStateHandle.get<String>("selectedCategory")
                            NewsFeedScreen(navController = navController, filters = filters, selectedCategoryFromDetails = selectedCategory)
                        }
                        composable("/filters") {
                            FilterScreen(navController = navController)
                        }
                        composable(
                            route = "/details/{id}",
                            arguments = listOf(navArgument("id") { defaultValue = "" })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            NewsDetailsScreen(navController = navController, id = id)
                        }
                    }
                }
            }
        }
    }
}
