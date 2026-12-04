package pk.skarduwheel.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pk.skarduwheel.app.LOCATIONS
import pk.skarduwheel.app.MainViewModel
import pk.skarduwheel.app.VEHICLE_TYPES
import pk.skarduwheel.app.formatPkr
import pk.skarduwheel.app.lakhLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellScreen(vm: MainViewModel) {
    val f = vm.form
    val show = f.showErrors
    val busy = vm.submitting
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) f.photo = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sell Your Vehicle", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = vm::goHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Sand,
                    titleContentColor = Ink,
                    navigationIconContentColor = Ink,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Photo
            Label("Vehicle photo")
            val photoBorder = if (show && f.photo == null) MaterialTheme.colorScheme.error else Line
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SandLight)
                    .border(1.5.dp, photoBorder, RoundedCornerShape(14.dp))
                    .clickable(enabled = !busy) {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
            ) {
                val photo = f.photo
                if (photo != null) {
                    AsyncImage(
                        model = photo,
                        contentDescription = "Selected vehicle photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.6f),
                        contentColor = Color.White,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                    ) {
                        Text("Change photo", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = Orange, modifier = Modifier.size(44.dp))
                        Text("Tap to add a photo", color = Ink, fontWeight = FontWeight.Medium)
                        Text("A clear photo sells faster", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            ErrorText(show, f.photoError())

            // 2. Vehicle type
            Label("Vehicle type")
            ChoiceGrid(VEHICLE_TYPES, f.type, perRow = 2, enabled = !busy, isError = show && f.type == null) {
                f.type = it
            }
            ErrorText(show, f.typeError())

            // 3. Make and model
            OutlinedTextField(
                value = f.title,
                onValueChange = { f.title = it.take(60) },
                label = { Text("Make and model") },
                placeholder = { Text("e.g. Suzuki Alto VXL") },
                singleLine = true,
                enabled = !busy,
                isError = show && f.titleError() != null,
                supportingText = message(if (show) f.titleError() else null),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // 4. Year
            OutlinedTextField(
                value = f.year,
                onValueChange = { v -> f.year = v.filter { it.isDigit() }.take(4) },
                label = { Text("Manufacturing year") },
                placeholder = { Text("e.g. 2018") },
                singleLine = true,
                enabled = !busy,
                isError = show && f.yearError() != null,
                supportingText = message(if (show) f.yearError() else null),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            // 5. Price
            val priceValue = f.price.toLongOrNull()
            val priceHint = if (priceValue != null && priceValue >= 1000) {
                formatPkr(priceValue) + (lakhLabel(priceValue)?.let { "  ($it)" } ?: "")
            } else null
            OutlinedTextField(
                value = f.price,
                onValueChange = { v -> f.price = v.filter { it.isDigit() }.take(10) },
                label = { Text("Asking price (PKR)") },
                placeholder = { Text("e.g. 2100000") },
                singleLine = true,
                enabled = !busy,
                isError = show && f.priceError() != null,
                supportingText = message(if (show && f.priceError() != null) f.priceError() else priceHint),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            // 6. Location
            Label("Location")
            ChoiceGrid(LOCATIONS, f.location, perRow = 3, enabled = !busy, isError = show && f.location == null) {
                f.location = it
            }
            ErrorText(show, f.locationError())

            // 7. Contact number
            OutlinedTextField(
                value = f.phone,
                onValueChange = { v -> f.phone = v.filter { it.isDigit() }.take(11) },
                label = { Text("Your contact number") },
                placeholder = { Text("03XXXXXXXXX") },
                singleLine = true,
                enabled = !busy,
                isError = show && f.phoneError() != null,
                supportingText = message(if (show) f.phoneError() else null),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            vm.submitError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = vm::submit,
                enabled = !busy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Posting… please wait")
                } else {
                    Text("Submit Advertisement", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }

            Text(
                text = "By posting, you confirm this vehicle is yours to sell and the details are true. " +
                    "Your contact number will be shown publicly. False or offensive ads will be removed.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Ink)
}

@Composable
private fun ErrorText(show: Boolean, error: String?) {
    if (show && error != null) {
        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

private fun message(text: String?): (@Composable () -> Unit)? {
    if (text == null) return null
    return { Text(text) }
}
