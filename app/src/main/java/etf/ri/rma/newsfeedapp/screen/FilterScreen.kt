package etf.ri.rma.newsfeedapp.screen

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.model.FiltersState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FilterScreen(navController: NavController) {
    val context = LocalContext.current
    val formatterDisplay = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

    val backStackEntry = navController.previousBackStackEntry
    val previousFilters = backStackEntry?.savedStateHandle?.get<FiltersState>("filters")
    val initialCategory = backStackEntry?.savedStateHandle?.get<String>("selectedCategory")
        ?: previousFilters?.category
        ?: "Sve"

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var startDate by remember { mutableStateOf(previousFilters?.startDate) }
    var endDate by remember { mutableStateOf(previousFilters?.endDate) }
    var showPicker by remember { mutableStateOf(false) }
    var unwantedWordInput by remember { mutableStateOf("") }
    var unwantedWords by remember { mutableStateOf(previousFilters?.unwantedWords ?: setOf()) }

    val selectedRange = if (startDate != null && endDate != null) {
        "${formatterDisplay.format(startDate!!)} - ${formatterDisplay.format(endDate!!)}"
    } else "Odaberite opseg datuma"

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        FilterChips(
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = selectedRange,
            modifier = Modifier
                .testTag("filter_daterange_display")
                .padding(8.dp),
            textAlign = TextAlign.Center
        )

        Button(
            onClick = { showPicker = true },
            modifier = Modifier.testTag("filter_daterange_button")
        ) {
            Text("Odaberi datume")
        }

        if (showPicker) {
            val calendar = Calendar.getInstance()
            DatePickerDialog(context, { _: DatePicker, year: Int, month: Int, day: Int ->
                val selected = Calendar.getInstance().apply { set(year, month, day) }.time
                if (startDate == null || (startDate != null && endDate != null)) {
                    startDate = selected
                    endDate = null
                } else {
                    endDate = selected
                }
                showPicker = false
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            TextField(
                value = unwantedWordInput,
                onValueChange = { unwantedWordInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_unwanted_input"),
                placeholder = { Text("Neželjena riječ") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val word = unwantedWordInput.trim()
                    if (word.isNotBlank() && unwantedWords.none { it.equals(word, ignoreCase = true) }) {
                        unwantedWords = unwantedWords + word
                        unwantedWordInput = ""
                    }
                },
                modifier = Modifier.testTag("filter_unwanted_add_button")
            ) {
                Text("Dodaj")
            }
        }

        LazyColumn(
            modifier = Modifier
                .testTag("filter_unwanted_list")
                .padding(top = 8.dp)
        ) {
            items(unwantedWords.toList()) { word ->
                Text(word)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // Sačuvaj odabranu kategoriju i filtere
                val filterState = FiltersState(selectedCategory, startDate, endDate, unwantedWords)
                navController.previousBackStackEntry?.savedStateHandle?.set("filters", filterState)
                navController.previousBackStackEntry?.savedStateHandle?.set("selectedCategory", selectedCategory) // <-- Sačuvaj kategoriju

                // Vratimo se na prethodni ekran
                navController.popBackStack()
            },
            modifier = Modifier.testTag("filter_apply_button")
        ) {
            Text("Primijeni filtere")
        }

        Button(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("Nazad")
        }
    }
}
