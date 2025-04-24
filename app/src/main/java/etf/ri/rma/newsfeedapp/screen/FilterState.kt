package etf.ri.rma.newsfeedapp.model

import java.text.SimpleDateFormat
import java.util.*

class FiltersState(
    val category: String,
    val startDate: Date?,
    val endDate: Date?,
    val unwantedWords: Set<String>
) : java.io.Serializable {
    fun parseDate(date: String): Date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).parse(date)
}