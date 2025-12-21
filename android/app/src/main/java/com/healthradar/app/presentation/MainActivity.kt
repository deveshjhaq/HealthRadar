package com.healthradar.app.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.healthradar.app.presentation.navigation.DeepLinkHandler
import com.healthradar.app.presentation.navigation.HealthRadarNavigation
import com.healthradar.app.presentation.theme.HealthRadarTheme
import com.healthradar.app.util.LanguageManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var languageManager: LanguageManager
    
    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase?.let { context ->
            // Apply language before activity creation
            if (::languageManager.isInitialized) {
                languageManager.updateContextLocale(context, languageManager.getCurrentLanguage())
            } else {
                context
            }
        })
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply language to activity
        languageManager.applyLanguageToActivity(this)
        
        setContent {
            HealthRadarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    // Handle deep links
                    LaunchedEffect(intent) {
                        handleIntent(intent, navController)
                    }
                    
                    HealthRadarNavigation(navController = navController)
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle new intent for deep links when app is already running
        intent?.let { newIntent ->
            // This will be handled in the LaunchedEffect above
            setIntent(newIntent)
        }
    }
    
    private fun handleIntent(intent: Intent, navController: androidx.navigation.NavController) {
        // Handle deep links from notifications or external sources
        if (intent.action == Intent.ACTION_VIEW) {
            DeepLinkHandler.handleDeepLink(intent, navController)
        }
    }
}
