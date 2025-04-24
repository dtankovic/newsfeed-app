package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.NewsData
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NewsDetailsScreen(navController: NavController, id: String) {
    /*if (id.isBlank()) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(48.dp))
            Text("Greška: ID vijesti nije prosleđen.")
            Button(onClick = { navController.popBackStack() }) {
                Text("Nazad")
            }
        }
        return
    }*/
    val allNews = remember { NewsData.getAllNews() }
    //println("🗃️ Dostupne vijesti: ${allNews.map { it.id }}")
    val selectedNews = allNews.find { it.id == id }

    if (selectedNews == null) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(48.dp))
            Text("Odabrana vijest nije pronađena", textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Nazad")
            }
        }
        return
    }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val currentDate = try { sdf.parse(selectedNews.publishedDate) } catch (e: Exception) { null }

    val relatedNews = remember(selectedNews) {
        allNews
            .filter { it.category == selectedNews.category && it.id != selectedNews.id }
            .sortedWith(compareBy(
                { other ->
                    val otherDate = try { sdf.parse(other.publishedDate) } catch (e: Exception) { null }
                    if (currentDate != null && otherDate != null) {
                        kotlin.math.abs(currentDate.time - otherDate.time)
                    } else {
                        Long.MAX_VALUE
                    }
                },
                { it.title }
            ))
            .take(2)
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text(
            text = selectedNews.title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag("details_title")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = selectedNews.snippet,
            modifier = Modifier.testTag("details_snippet")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = selectedNews.category,
            modifier = Modifier.testTag("details_category")
        )

        Text(
            text = selectedNews.source,
            modifier = Modifier.testTag("details_source")
        )

        Text(
            text = selectedNews.publishedDate,
            modifier = Modifier.testTag("details_date")
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Povezane vijesti iz iste kategorije")

        relatedNews.forEachIndexed { index, newsItem ->
            Text(
                text = newsItem.title,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable {
                        navController.navigate("/details/${newsItem.id}") {
                            popUpTo("/details/{id}") { inclusive = true }
                        }
                    }
                    .testTag("related_news_title_${index + 1}")
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.testTag("details_close_button")
        ) {
            Text("Zatvori detalje")
        }
    }
    println("VRIJEDNOST ID-a IZ NAVIGACIJE: $id")
    println("SVE VIJESTI: ${allNews.map { it.id }}")
}
