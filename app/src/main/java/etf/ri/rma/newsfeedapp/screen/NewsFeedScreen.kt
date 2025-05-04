package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.NewsData
import etf.ri.rma.newsfeedapp.model.FiltersState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NewsFeedScreen(
    navController: NavController? = null,
    filters: FiltersState? = null,
    selectedCategoryFromDetails: String? = null,
    onMoreFiltersClick: (String) -> Unit = {}
) {
    // Kategorija kao reaktivna vrijednost iz SavedStateHandle
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    val initialCategory = selectedCategoryFromDetails ?: filters?.category ?: "Sve"
    val izabranaKategorija by savedStateHandle
        ?.getStateFlow("selectedCategory", initialCategory)
        ?.collectAsState() ?: remember { mutableStateOf(initialCategory) }

    // Preuzimanje ažuriranih filtera
    val updatedFilters = savedStateHandle?.get<FiltersState>("filters") ?: filters

    val vijesti = NewsData.getAllNews()
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val filtriraneVijesti = vijesti.filter { item ->
        val matchesCategory = izabranaKategorija == "Sve" || item.category == izabranaKategorija

        val matchesDate = updatedFilters?.let { filter ->
            val date = try { inputFormat.parse(item.publishedDate) } catch (e: Exception) { null }
            date != null &&
                    (filter.startDate == null || !date.before(filter.startDate)) &&
                    (filter.endDate == null || !date.after(filter.endDate))
        } ?: true

        val matchesWords = updatedFilters?.unwantedWords?.none { word ->
            item.title.contains(word, ignoreCase = true) ||
                    item.snippet.contains(word, ignoreCase = true)
        } ?: true

        matchesCategory && matchesDate && matchesWords
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(14.dp)) {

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

        Spacer(modifier = Modifier.height(12.dp))

        if (filtriraneVijesti.isEmpty()) {
            MessageCard("Nema pronađenih vijesti u kategoriji $izabranaKategorija")
        } else {
            NewsList(news = filtriraneVijesti, onItemClick = {
                savedStateHandle?.set("selectedCategory", izabranaKategorija)
                navController?.navigate("/details/${it.id}")
            })
        }
    }
}
