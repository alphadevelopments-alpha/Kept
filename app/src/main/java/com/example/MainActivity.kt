package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.ai.configureAppCheck
import com.example.ui.KeptApp
import com.example.ui.theme.KeptTheme
import com.example.ui.viewmodel.KeptViewModel
import com.example.util.ShareIntentParser

class MainActivity : ComponentActivity() {

    private val viewModel: KeptViewModel by viewModels {
        val container = AppContainer(applicationContext)
        KeptViewModel.Factory(container.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with the launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        // Handle cold-start share only once (never re-trigger on configuration changes)
        if (savedInstanceState == null) {
            processShareIntent(intent)
        }

        setContent {
            KeptTheme {
                KeptApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processShareIntent(intent)
    }

    private fun processShareIntent(incomingIntent: Intent?) {
        val shared = ShareIntentParser.extract(incomingIntent, referrer) ?: return
        // Clear the action after consuming so rotations/restarts won't save duplicates
        incomingIntent?.action = Intent.ACTION_MAIN
        viewModel.handleIncomingShare(
            url = shared.url,
            noteText = shared.noteText,
            imageUri = shared.imageUri,
            detectedPlatform = shared.detectedPlatform
        )
    }
}
