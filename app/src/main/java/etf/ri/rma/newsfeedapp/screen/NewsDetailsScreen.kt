import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import etf.ri.rma.newsfeedapp.data.network.ImagaDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.launch

@Composable
fun NewsDetailsScreen(
    navController: NavController,
    id: String,
    newsDAO: NewsDAO,
    imageDAO: ImagaDAO
) {
    val coroutineScope = rememberCoroutineScope()
    var news by remember { mutableStateOf<NewsItem?>(null) }
    var related by remember { mutableStateOf<List<NewsItem>>(emptyList()) }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(id) {
        news = newsDAO.getAllStories().find { it.uuid == id }

        news?.let { item ->
            if (related.isEmpty()) {
                related = newsDAO.getSimilarStories(item.uuid)
            }
            item.imageUrl?.let { url ->
                if (item.imageTags.isEmpty()) {
                    tags = imageDAO.getTags(url)
                    item.imageTags.addAll(tags)
                } else {
                    tags = item.imageTags
                }
            }
        }
    }

    news?.let { selectedNews ->
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(selectedNews.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Slika vijesti",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = selectedNews.title,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = selectedNews.snippet)
            Text(text = selectedNews.category)
            Text(text = selectedNews.source)
            Text(text = selectedNews.publishedDate)

            Spacer(modifier = Modifier.height(16.dp))

            if (tags.isNotEmpty()) {
                Text("Tagovi slike:")
                tags.forEach {
                    Text("- $it")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Slične vijesti:")
            related.forEach {
                Text(text = it.title, modifier = Modifier.clickable {
                    navController.navigate("/details/${it.uuid}") {
                        popUpTo("/details/{id}") { inclusive = true }
                    }
                })
            }
            Spacer(modifier = Modifier.height(50.dp))
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.testTag("details_close_button")
            ) {
                Text("Zatvori detalje")
            }
        }
    } ?: run {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Text("Greška: Vijest nije pronađena.")
        }
    }
}
