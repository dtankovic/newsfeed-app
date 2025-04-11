package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import etf.ri.rma.newsfeedapp.R
import etf.ri.rma.newsfeedapp.model.NewsItem

@Composable
fun StandardNewsCard(item: NewsItem) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
        shape = RectangleShape,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainer
        )
    ) {
        Row(modifier = Modifier.padding(16.dp)) {

            // LEFT: Image placeholder
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vijesti2),
                    contentDescription = "Image placeholder",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .height(100.dp)
                        .fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.width(12.dp)) // razmak između slike i teksta

            // RIGHT: Text content
            Column(modifier = Modifier.fillMaxWidth()) {

                // Title Line 1
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface
                    )

                Spacer(modifier = Modifier.height(12.dp))

                // Snippet
                    Text(
                        text = item.snippet,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                Spacer(modifier = Modifier.height(16.dp))

                // Source + Date
                    Text(
                        text = item.source + ' ' + item.publishedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.outline
                    )
            }
        }
    }
}
