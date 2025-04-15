package etf.ri.rma.newsfeedapp.screen


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import etf.ri.rma.newsfeedapp.data.NewsData
import etf.ri.rma.newsfeedapp.model.NewsItem

@Composable
fun NewsFeedScreen() {
    var izabranaKategorija by remember { mutableStateOf("Sve") }//pocinje sa svim vijestima
    val vijesti = NewsData.getAllNews()

    val filtriraneVijesti = if (izabranaKategorija == "Sve") vijesti
    else vijesti.filter { it.category == izabranaKategorija}

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        //selectedCategory je sada lista
        FilterChips(
            selectedCategory = listOf(izabranaKategorija),
            onCategorySelected = { izabranaKategorija += it }
        )

        if (filtriraneVijesti.isEmpty()) {
            MessageCard("Nema pronađenih vijesti u kategoriji $izabranaKategorija")
        } else {
            NewsList(filtriraneVijesti)
        }
    }
}






