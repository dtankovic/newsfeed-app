import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.FiltersState
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.screen.FilterChips
import etf.ri.rma.newsfeedapp.screen.MessageCard
import etf.ri.rma.newsfeedapp.screen.NewsList

@Composable
fun NewsFeedScreen(
    navController: NavController? = null,
    filters: FiltersState? = null,
    selectedCategoryFromDetails: String? = null,
    newsDAO: NewsDAO, // ✅ dodan parametar
    onMoreFiltersClick: (String) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    val initialCategory = selectedCategoryFromDetails ?: filters?.category ?: "Sve"
    val izabranaKategorija by savedStateHandle
        ?.getStateFlow("selectedCategory", initialCategory)
        ?.collectAsState() ?: remember { mutableStateOf(initialCategory) }

    val vijesti = remember { mutableStateListOf<NewsItem>() }
    val (loading, setLoading) = remember { mutableStateOf(false) }

    LaunchedEffect(izabranaKategorija) {
        setLoading(true)
        if (izabranaKategorija != "Sve") {
            val fetched = newsDAO.getTopStoriesByCategory(izabranaKategorija.lowercase())
            val stare: List<NewsItem> = newsDAO.getAllStories().filter { it.category == izabranaKategorija }
            val nove = fetched.filterNot { nov -> stare.any { stara -> stara.uuid == nov.uuid } }

            val combined = (fetched + stare).distinctBy { it.uuid }.map {
                it.copy(isFeatured = fetched.any { f -> f.uuid == it.uuid })
            }
            vijesti.clear()
            vijesti.addAll(combined)
        } else {
            vijesti.clear()
            vijesti.addAll(newsDAO.getAllStories())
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

        if (loading) {
            CircularProgressIndicator()
        } else if (vijesti.isEmpty()) {
            MessageCard("Nema pronađenih vijesti")
        } else {
            NewsList(news = vijesti, onItemClick = {
                savedStateHandle?.set("selectedCategory", izabranaKategorija)
                navController?.navigate("/details/${it.uuid}")
            })
        }
    }
}
