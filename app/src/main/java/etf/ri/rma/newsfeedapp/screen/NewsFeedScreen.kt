package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.local.SavedNewsDAO
import etf.ri.rma.newsfeedapp.data.local.toNewsItem
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.FiltersState
import etf.ri.rma.newsfeedapp.model.NewsItem

@Composable
fun NewsFeedScreen(
    dao: SavedNewsDAO,
    navController: NavController,
    filters: FiltersState? = null,
    selectedCategoryFromDetails: String? = null,
    onMoreFiltersClick: (String) -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    val initialCategory = selectedCategoryFromDetails ?: filters?.category ?: "Sve"
    val izabranaKategorijaState = savedStateHandle
        ?.getStateFlow("selectedCategory", initialCategory)
        ?.collectAsState()

    val izabranaKategorija = izabranaKategorijaState?.value ?: initialCategory

    val vijesti = remember { mutableStateListOf<NewsItem>() }
    val (loading, setLoading) = remember { mutableStateOf(false) }

    LaunchedEffect(izabranaKategorija) {
        setLoading(true)
        if (izabranaKategorija != "Sve") {
            try {
                val fetched = NewsDAO.getTopStoriesByCategory(izabranaKategorija.lowercase(), dao)
                val stare: List<NewsItem> = NewsDAO.getAllStories(dao).filter { it.category == izabranaKategorija }
                val nove = fetched.filterNot { stare.any { s -> s.uuid == it.uuid } }

                val combined = (fetched + stare).distinctBy { it.uuid }.map {
                    it.copy(isFeatured = fetched.any { f -> f.uuid == it.uuid })
                }

                vijesti.clear()
                vijesti.addAll(combined)
            } catch (e: Exception) {
                // Fallback na lokalne vijesti iz Room baze
                val lokalneVijesti = dao.getNewsWithCategory(izabranaKategorija)
                    .map { it.toNewsItem() }

                vijesti.clear()
                vijesti.addAll(lokalneVijesti)
            }
        } else {
            try {
                vijesti.clear()
                vijesti.addAll(NewsDAO.getAllStories(dao))
            } catch (e: Exception) {
                // Fallback: sve vijesti iz Room baze
                val lokalneVijesti = dao.allNews()
                    .map { it.toNewsItem() }
                vijesti.clear()
                vijesti.addAll(lokalneVijesti)
            }
        }
        setLoading(false)
    }


    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        FilterChips(
            selectedCategory = izabranaKategorija,
            onCategorySelected = {
                if (it == "Više filtera ...") {
                    onMoreFiltersClick(izabranaKategorija)
                } else {
                    savedStateHandle?.set("selectedCategory", it)
                }
            }
        )

        when {
            loading -> CircularProgressIndicator()
            vijesti.isEmpty() -> MessageCard("Nema pronađenih vijesti")
            else -> NewsList(news = vijesti, onItemClick = {
                savedStateHandle?.set("selectedCategory", izabranaKategorija)
                navController.navigate("details/${it.uuid}")
            })
        }
    }
}