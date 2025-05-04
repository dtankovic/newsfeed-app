package etf.ri.rma.newsfeedapp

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
import etf.ri.rma.newsfeedapp.screen.NewsFeedScreen
import etf.ri.rma.newsfeedapp.screen.NewsDetailsScreen
import etf.ri.rma.newsfeedapp.model.FiltersState
import etf.ri.rma.newsfeedapp.ui.theme.NewsFeedAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                            NewsFeedScreen(
                                navController = navController,
                                filters = filters,
                                selectedCategoryFromDetails = selectedCategory,
                                onMoreFiltersClick = { currentCategory ->
                                    // ⬅️ Ovo dodaje selektovanu kategoriju prije otvaranja /filters
                                    navController.currentBackStackEntry?.savedStateHandle?.set("selectedCategory", currentCategory)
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
                            NewsDetailsScreen(navController = navController, id = id)
                        }
                    }
                }
            }
        }
    }
}
