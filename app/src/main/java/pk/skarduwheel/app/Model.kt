package pk.skarduwheel.app

import android.net.Uri
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale

/** The five fixed locations served by version 1. Must match the check in supabase/setup.sql. */
val LOCATIONS = listOf("Skardu", "Kharmang", "Shigar", "Roundu", "Khaplu")
val VEHICLE_TYPES = listOf("Car", "Motorcycle")

data class Ad(
    val id: Long,
    val type: String,
    val title: String,
    val year: Int,
    val price: Long,
    val location: String,
    val phone: String,
    val imageUrl: String,
    val thumbUrl: String,
)

/** What a seller submits, after validation. */
data class AdDraft(
    val type: String,
    val title: String,
    val year: Int,
    val price: Long,
    val location: String,
    val phone: String,
    val photo: Uri,
)

fun parseAds(json: String): List<Ad> {
    val arr = JSONArray(json)
    return List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val image = if (o.isNull("image_url")) "" else o.getString("image_url")
        val thumb = if (o.isNull("thumb_url")) image else o.getString("thumb_url")
        Ad(
            id = o.optLong("id"),
            type = o.optString("vehicle_type"),
            title = o.optString("title"),
            year = o.optInt("year"),
            price = o.optLong("price"),
            location = o.optString("location"),
            phone = o.optString("phone"),
            imageUrl = image,
            thumbUrl = thumb,
        )
    }
}

fun formatPkr(value: Long): String =
    "PKR " + NumberFormat.getNumberInstance(Locale.US).format(value)

/** "21 lakh" / "1.25 crore", the way prices are spoken locally. */
fun lakhLabel(value: Long): String? {
    fun trim(x: Double) = String.format(Locale.US, "%.2f", x).trimEnd('0').trimEnd('.')
    return when {
        value >= 10_000_000 -> trim(value / 10_000_000.0) + " crore"
        value >= 100_000 -> trim(value / 100_000.0) + " lakh"
        else -> null
    }
}

/** 03551234502 -> 0355-1234502 */
fun formatPhone(phone: String): String =
    if (phone.length == 11) phone.substring(0, 4) + "-" + phone.substring(4) else phone
