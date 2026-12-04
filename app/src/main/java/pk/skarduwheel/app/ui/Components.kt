package pk.skarduwheel.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pk.skarduwheel.app.Ad
import pk.skarduwheel.app.BuildConfig
import pk.skarduwheel.app.formatPhone

@Composable
fun TypeChip(type: String) {
    Surface(shape = RoundedCornerShape(50), color = OrangeSoft, contentColor = Orange) {
        Text(
            text = type,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun IconLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Muted, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A row of large, easy-to-tap choice buttons (vehicle type, location). */
@Composable
fun ChoiceGrid(
    options: List<String>,
    selected: String?,
    perRow: Int,
    enabled: Boolean,
    isError: Boolean,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(perRow).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                row.forEach { option ->
                    val isSelected = option == selected
                    Surface(
                        onClick = { onSelect(option) },
                        enabled = enabled,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Orange else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else Ink,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected -> Orange
                                isError -> MaterialTheme.colorScheme.error
                                else -> Line
                            },
                        ),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(option, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

fun dialSeller(context: Context, phone: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No phone app found on this device", Toast.LENGTH_SHORT).show()
    }
}

/** Google Play requires apps with user-posted content to let people report bad content. */
fun reportAd(context: Context, ad: Ad) {
    val subject = "Report ad #${ad.id}"
    val body = "Ad #${ad.id}: ${ad.title}, ${ad.location}, ${formatPhone(ad.phone)}\n\nReason for report: "
    val uri = Uri.parse(
        "mailto:${BuildConfig.REPORT_EMAIL}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}",
    )
    try {
        context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Please email ${BuildConfig.REPORT_EMAIL} to report this ad",
            Toast.LENGTH_LONG,
        ).show()
    }
}
