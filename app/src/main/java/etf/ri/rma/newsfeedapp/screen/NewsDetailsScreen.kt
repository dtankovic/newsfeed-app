package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import etf.ri.rma.newsfeedapp.data.SavedNewsDAO
import etf.ri.rma.newsfeedapp.data.local.toNewsItem
import etf.ri.rma.newsfeedapp.data.network.ImageDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NewsDetailsScreen(navController: NavController, id: String, dao: SavedNewsDAO) {
    var news by remember { mutableStateOf<NewsItem?>(null) }
    var related by remember { mutableStateOf<List<NewsItem>>(emptyList()) }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id) {
        withContext(Dispatchers.IO) {
            try {
                val foundOnline = NewsDAO.getAllStories(dao).find { it.uuid == id }
                val localNewsWithTags = dao.findByUUIDWithTags(id)  // Ispravka ovdje
                news = foundOnline ?: localNewsWithTags?.toNewsItem()

                news?.let { currentNews ->
                    related = try {
                        NewsDAO.getSimilarStories(currentNews.uuid)
                    } catch (e: Exception) {
                        val offlineTags = localNewsWithTags?.tags?.map { it.value } ?: emptyList()
                        dao.getSimilarNews(offlineTags.take(2)) // VEĆ vraća List<NewsItem>, nema mapiranja!
                    }

                    tags = try {
                        currentNews.imageUrl?.let { ImageDAO.getTags(it) }
                    } catch (e: Exception) {
                        localNewsWithTags?.tags?.map { it.value } ?: emptyList()
                    } ?: emptyList()

                    currentNews.imageTags.clear()
                    currentNews.imageTags.addAll(tags.map { Tag(it) })
                }
            } catch (e: Exception) {
                error = "Failed to load news details: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }


    // Rest of your composable remains the same...
    if (isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Loading news details...")
        }
    } else if (error != null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(error!!)
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.testTag("details_error_back_button")
            ) {
                Text("Go Back")
            }
        }
    } else if (news == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text("News not found")
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.testTag("details_not_found_back_button")
            ) {
                Text("Go Back")
            }
        }
    } else {
        val selectedNews = news!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(selectedNews.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "News image",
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
            Text(text = "Category: ${selectedNews.category}")
            Text(text = "Source: ${selectedNews.source}")
            Text(text = "Published: ${selectedNews.publishedDate}")

            Spacer(modifier = Modifier.height(16.dp))

            if (tags.isNotEmpty()) {
                Text("Image tags:", style = MaterialTheme.typography.titleMedium)
                tags.forEach { tag ->
                    Text("- $tag")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (related.isNotEmpty()) {
                Text("Related news:", style = MaterialTheme.typography.titleMedium)
                related.forEach { relatedNews ->
                    Text(
                        text = relatedNews.title,
                        modifier = Modifier
                            .clickable {
                                navController.navigate("/details/${relatedNews.uuid}") {
                                    popUpTo("/details/{id}") { inclusive = true }
                                }
                            }
                            .padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("details_close_button")
            ) {
                Text("Close Details")
            }
        }
    }
}