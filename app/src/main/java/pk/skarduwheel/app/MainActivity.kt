package pk.skarduwheel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import pk.skarduwheel.app.ui.DetailScreen
import pk.skarduwheel.app.ui.HomeScreen
import pk.skarduwheel.app.ui.SellScreen
import pk.skarduwheel.app.ui.SkarduTheme

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkarduTheme {
                App(vm)
            }
        }
    }
}

@Composable
private fun App(vm: MainViewModel) {
    BackHandler(enabled = vm.screen != Screen.Home) { vm.goHome() }
    when (val s = vm.screen) {
        Screen.Home -> HomeScreen(vm)
        Screen.Sell -> SellScreen(vm)
        is Screen.Detail -> DetailScreen(ad = s.ad, onBack = vm::goHome)
    }
}
