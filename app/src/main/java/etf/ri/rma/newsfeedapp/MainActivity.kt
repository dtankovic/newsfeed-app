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
import etf.ri.rma.newsfeedapp.screen.FilterScreen
import etf.ri.rma.newsfeedapp.model.FiltersState
import etf.ri.rma.newsfeedapp.ui.theme.NewsFeedAppTheme
import etf.ri.rma.newsfeedapp.data.network.ImagaDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.data.network.TestS3PripremljenRetrofit
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Priprema Retrofit DAO instanci
        val retrofitHelper = TestS3PripremljenRetrofit()
        val client = OkHttpClient.Builder().build()
        val newsDAO: NewsDAO = retrofitHelper.getNewsDAOwithBaseURL("https://example.com/", client)
        val imageDAO: ImagaDAO = retrofitHelper.getImaggaDAOwithBaseURL("https://example.com/", client)

        setContent {
            NewsFeedAppTheme {
                val navController = rememberNavController()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(navController = navController, startDestination = "/") {
                        composable("/") { backStackEntry ->
                            val filters =
                                backStackEntry.savedStateHandle.get<FiltersState>("filters")
                            val selectedCategory =
                                backStackEntry.savedStateHandle.get<String>("selectedCategory")
                            val newsDAO = NewsDAO() // instanca

                            NewsFeedScreen(
                                navController = navController,
                                filters = filters,
                                selectedCategoryFromDetails = selectedCategory,
                                newsDAO = newsDAO, // prosljeđuješ DAO
                                onMoreFiltersClick = { currentCategory ->
                                    navController.currentBackStackEntry?.savedStateHandle?.set(
                                        "selectedCategory",
                                        currentCategory
                                    )
                                    navController.navigate("/filters")
                                }
                            )
                        }
                        composable("/filters") {
                            FilterScreen(navController = navController)
                        }
                        composable(
                            route = "/details/{id}",
                            arguments = listOf(navArgument("id") { defaultValue = "" })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            NewsDetailsScreen(
                                navController = navController,
                                id = id,
                                newsDAO = newsDAO,
                                imageDAO = imageDAO
                            )
                        }
                    }
                }
            }
        }
    }
}
