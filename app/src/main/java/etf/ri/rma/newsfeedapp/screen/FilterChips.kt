package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp

@Composable
fun FilterChips(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val kategorijeRed1 = listOf("Sve", "Politika", "Sport", "Nauka/tehnologija")
    val kategorijeRed2 = listOf("Moda", "Biznis", "Oglasi", "Više filtera ...")
    val listaChipova = mapOf(
        "Politika" to "filter_chip_pol",
        "Sport" to "filter_chip_spo",
        "Nauka/tehnologija" to "filter_chip_sci",
        "Sve" to "filter_chip_all",
        "Kultura" to "filter_chip_kult",
        "Moda" to "filter_chip_moda",
        "Biznis" to "filter_chip_biz",
        "Oglasi" to "filter_chip_ogl",
        "Više filtera ..." to "filter_chip_more"
    )

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            kategorijeRed1.forEach { category ->
                FilterChip(
                    onClick = { onCategorySelected(category) },
                    selected = selectedCategory == category && category != "Više filtera ...",
                    modifier = Modifier
                        .semantics {
                            this.selected = (selectedCategory == category && category != "Više filtera ...")
                        }
                        .testTag(listaChipova[category] ?: ""),
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            kategorijeRed2.forEach { category ->
                FilterChip(
                    onClick = { onCategorySelected(category) },
                    selected = selectedCategory == category && category != "Više filtera ...",
                    modifier = Modifier
                        .semantics {
                            this.selected = (selectedCategory == category && category != "Više filtera ...")
                        }
                        .testTag(listaChipova[category] ?: ""),
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
