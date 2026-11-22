package com.dietpizza.rxplayer

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.dietpizza.rxplayer.core.model.AppearanceSettings
import com.dietpizza.rxplayer.core.model.ThemeMode
import com.dietpizza.rxplayer.core.ui.RxActivity
import com.dietpizza.rxplayer.feature.settings.SettingsActivity
import com.dietpizza.rxplayer.ui.RxApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Launcher activity: permission gate + the Gallery / Videos / Network tabs. */
@AndroidEntryPoint
class MainActivity : RxActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setRxContent {
            RxApp(onOpenSettings = { startActivity(SettingsActivity.intent(this)) })
        }
        syncSplashThemeWithAppearance()
    }

    /**
     * The system splash is drawn before any app code runs, so it can only follow the in-app
     * appearance via a theme the system stores for the next cold start.
     */
    private fun syncSplashThemeWithAppearance() {
        lifecycleScope.launch {
            appearanceRepository.appearance
                .map { it.splashTheme() }
                .distinctUntilChanged()
                .collect { splashScreen.setSplashScreenTheme(it) }
        }
    }

    private fun AppearanceSettings.splashTheme(): Int = when (themeMode) {
        ThemeMode.SYSTEM -> if (dynamicColor) R.style.Theme_RxPlayer else R.style.Theme_RxPlayer_Splash_Coral
        ThemeMode.LIGHT -> if (dynamicColor) R.style.Theme_RxPlayer_Splash_DynamicLight else R.style.Theme_RxPlayer_Splash_CoralLight
        ThemeMode.DARK -> if (dynamicColor) R.style.Theme_RxPlayer_Splash_DynamicDark else R.style.Theme_RxPlayer_Splash_CoralDark
    }
}
