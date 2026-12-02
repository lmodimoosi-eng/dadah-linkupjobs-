package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AiCvRepository
import com.example.ai.configureAppCheck
import com.example.data.DadahDatabase
import com.example.data.DadahRepository
import com.example.ui.DadahAppScreen
import com.example.ui.DadahViewModel
import com.example.ui.LogoSplashScreen
import com.example.ui.theme.DadahLinkupTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0A1A5A.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF061138.toInt())
        )
        setContent {
            DadahLinkupTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(250),
        label = "splash_to_app"
    ) { isSplash ->
        if (isSplash) {
            LogoSplashScreen(
                onLogoTapped = { showSplash = false }
            )
        } else {
            val dadahViewModel: DadahViewModel = viewModel(
                key = "dadah_main_vm",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val database = DadahDatabase.getInstance(app)
                        DadahViewModel(
                            repository = DadahRepository(
                                listingDao = database.listingDao(),
                                userProfileDao = database.userProfileDao(),
                                chatMessageDao = database.chatMessageDao()
                            ),
                            aiCvRepository = AiCvRepository()
                        )
                    }
                }
            )
            DadahAppScreen(viewModel = dadahViewModel)
        }
    }
}
