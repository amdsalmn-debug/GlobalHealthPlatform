package com.salman.health.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.salman.health.mobile.ads.AdsConsentManager
import com.salman.health.mobile.ads.AdsState
import com.salman.health.mobile.camera.FoodCameraScreen
import com.salman.health.mobile.camera.FoodVisionViewModel
import com.salman.health.mobile.health.HealthScreen
import com.salman.health.mobile.meal.ManualMealScreen
import com.salman.health.mobile.settings.AboutScreen
import com.salman.health.mobile.ui.HomeDashboardScreen
import com.salman.health.mobile.ui.MedicalDisclaimerScreen
import com.salman.health.mobile.ui.theme.GlobalHealthPlatformTheme
import com.salman.health.mobile.viewmodel.RootViewModel
import com.salman.health.mobile.weather.WeatherScreen
import dagger.hilt.android.AndroidEntryPoint

private enum class AppDestination(val label: String) {
    HOME("Özet"),
    CAMERA("Kamera"),
    MEAL("Beslenme"),
    WEATHER("Hava Durumu"),
    HEALTH("Sağlık"),
    SETTINGS("Ayarlar"),
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // GDPR/UMP onay akışı: reklamlar yalnızca bu tamamlandıktan ve izin verildikten sonra
        // yüklenir. Reklamsız akış (tıbbi içerik, temel ekranlar) bu akıştan etkilenmez.
        AdsConsentManager(this).gatherConsent { canRequestAds -> AdsState.update(canRequestAds) }

        setContent {
            GlobalHealthPlatformTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val rootViewModel: RootViewModel = hiltViewModel()
                    val disclaimerAccepted by rootViewModel.isMedicalDisclaimerAccepted.collectAsState()
                    when (disclaimerAccepted) {
                        null -> Unit // DataStore henüz okunuyor; kısa an için boş ekran yeterli.
                        false -> MedicalDisclaimerScreen(onAccept = rootViewModel::acceptMedicalDisclaimer)
                        true -> RootNavigation()
                    }
                }
            }
        }
    }
}

@Composable
private fun RootNavigation() {
    var current by remember { mutableStateOf(AppDestination.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = current == AppDestination.HOME,
                    onClick = { current = AppDestination.HOME },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(AppDestination.HOME.label) },
                )
                NavigationBarItem(
                    selected = current == AppDestination.CAMERA,
                    onClick = { current = AppDestination.CAMERA },
                    icon = { Icon(Icons.Filled.CameraAlt, contentDescription = null) },
                    label = { Text(AppDestination.CAMERA.label) },
                )
                NavigationBarItem(
                    selected = current == AppDestination.MEAL,
                    onClick = { current = AppDestination.MEAL },
                    icon = { Icon(Icons.Filled.Restaurant, contentDescription = null) },
                    label = { Text(AppDestination.MEAL.label) },
                )
                NavigationBarItem(
                    selected = current == AppDestination.WEATHER,
                    onClick = { current = AppDestination.WEATHER },
                    icon = { Icon(Icons.Filled.Cloud, contentDescription = null) },
                    label = { Text(AppDestination.WEATHER.label) },
                )
                NavigationBarItem(
                    selected = current == AppDestination.HEALTH,
                    onClick = { current = AppDestination.HEALTH },
                    icon = { Icon(Icons.Filled.FavoriteBorder, contentDescription = null) },
                    label = { Text(AppDestination.HEALTH.label) },
                )
                NavigationBarItem(
                    selected = current == AppDestination.SETTINGS,
                    onClick = { current = AppDestination.SETTINGS },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(AppDestination.SETTINGS.label) },
                )
            }
        },
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (current) {
                AppDestination.HOME -> HomeDashboardScreen()
                AppDestination.CAMERA -> {
                    val viewModel: FoodVisionViewModel = hiltViewModel()
                    FoodCameraScreen(viewModel = viewModel, onClose = { current = AppDestination.HOME })
                }
                AppDestination.MEAL -> ManualMealScreen()
                AppDestination.WEATHER -> WeatherScreen()
                AppDestination.HEALTH -> HealthScreen()
                AppDestination.SETTINGS -> AboutScreen()
            }
        }
    }
}
