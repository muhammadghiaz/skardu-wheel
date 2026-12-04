package pk.skarduwheel.app

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Calendar

sealed interface Screen {
    data object Home : Screen
    data object Sell : Screen
    data class Detail(val ad: Ad) : Screen
}

/** The Sell Your Vehicle form. Kept in the ViewModel so it survives screen rotation. */
class SellForm {
    var photo by mutableStateOf<Uri?>(null)
    var type by mutableStateOf<String?>(null)
    var title by mutableStateOf("")
    var year by mutableStateOf("")
    var price by mutableStateOf("")
    var location by mutableStateOf<String?>(null)
    var phone by mutableStateOf("")
    var showErrors by mutableStateOf(false)

    fun photoError() = if (photo == null) "Please add a photo of the vehicle" else null
    fun typeError() = if (type == null) "Choose Car or Motorcycle" else null
    fun titleError() = if (title.trim().length < 2) "Enter the make and model" else null

    fun yearError(): String? {
        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1
        val y = year.toIntOrNull()
        return when {
            year.isBlank() -> "Enter the manufacturing year"
            y == null || y < 1960 || y > maxYear -> "Enter a valid year (1960 to $maxYear)"
            else -> null
        }
    }

    fun priceError(): String? {
        val p = price.toLongOrNull()
        return when {
            price.isBlank() -> "Enter the asking price"
            p == null || p < 1000 -> "Enter a valid price in PKR"
            else -> null
        }
    }

    fun locationError() = if (location == null) "Choose a location" else null

    fun phoneError() =
        if (!PHONE.matches(phone)) "Enter an 11-digit mobile number starting with 03" else null

    fun isValid() = listOf(
        photoError(), typeError(), titleError(), yearError(),
        priceError(), locationError(), phoneError(),
    ).all { it == null }

    fun reset() {
        photo = null; type = null; title = ""; year = ""; price = ""
        location = null; phone = ""; showErrors = false
    }

    private companion object {
        val PHONE = Regex("^03\\d{9}$")
    }
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AdRepository(app)

    var screen by mutableStateOf<Screen>(Screen.Home)
        private set
    var ads by mutableStateOf(repo.cachedAds())
        private set
    var loading by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set
    var submitting by mutableStateOf(false)
        private set
    var submitError by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    val form = SellForm()

    init {
        refresh()
    }

    fun refresh() {
        if (loading) return
        loading = true
        loadError = null
        viewModelScope.launch {
            try {
                ads = repo.fetchAds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadError = friendly(e)
            } finally {
                loading = false
            }
        }
    }

    fun open(target: Screen) {
        screen = target
    }

    fun goHome() {
        screen = Screen.Home
        submitError = null
    }

    fun clearMessage() {
        message = null
    }

    fun submit() {
        if (submitting) return
        form.showErrors = true
        submitError = null
        if (!form.isValid()) {
            submitError = "Please fix the highlighted fields."
            return
        }
        val draft = AdDraft(
            type = form.type!!,
            title = form.title.trim().replace(Regex("\\s+"), " "),
            year = form.year.toInt(),
            price = form.price.toLong(),
            location = form.location!!,
            phone = form.phone,
            photo = form.photo!!,
        )
        submitting = true
        viewModelScope.launch {
            try {
                repo.publish(draft)
                form.reset()
                screen = Screen.Home
                message = "Your advertisement has been posted"
                refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                submitError = friendly(e)
            } finally {
                submitting = false
            }
        }
    }

    private fun friendly(e: Throwable): String = when (e) {
        is UnknownHostException, is ConnectException, is SocketTimeoutException ->
            "No internet connection. Check your connection and try again."
        else -> e.message ?: "Something went wrong. Please try again."
    }
}
