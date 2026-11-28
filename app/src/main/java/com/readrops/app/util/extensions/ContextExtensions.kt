@file:Suppress("DEPRECATION")

package com.readrops.app.util.extensions

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import com.readrops.app.util.theme.AppTheme
import com.readrops.app.util.theme.readropsColorScheme

fun Context.openUrl(url: String) = startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

fun Context.openInCustomTab(url: String, theme: String?, color: Color) {
    val selectedTheme = AppTheme.fromPreference(theme.orEmpty())
    val colorScheme = when (selectedTheme) {
        AppTheme.LIGHT -> CustomTabsIntent.COLOR_SCHEME_LIGHT
        AppTheme.DARK, AppTheme.OLED -> CustomTabsIntent.COLOR_SCHEME_DARK
        AppTheme.SYSTEM -> CustomTabsIntent.COLOR_SCHEME_SYSTEM
    }
    val colors = CustomTabColorSchemeParams.Builder().apply {
        if (selectedTheme == AppTheme.OLED) {
            val oled = readropsColorScheme(useDarkTheme = true, useOledTheme = true)
            setToolbarColor(oled.surfaceContainer.toArgb())
            setNavigationBarColor(oled.background.toArgb())
        } else {
            setToolbarColor(color.toArgb())
        }
    }.build()

    CustomTabsIntent.Builder()
        .setDefaultColorSchemeParams(colors)
        .setShareState(CustomTabsIntent.SHARE_STATE_ON)
        .setUrlBarHidingEnabled(true)
        .setColorScheme(colorScheme)
        .build()
        .launchUrl(this, url.toUri())
}

// TODO arbitrary value, we might want to use windowClasses in the future
fun Context.isTabletUi(): Boolean {
    val configuration = resources.configuration
    return configuration.smallestScreenWidthDp >= 720
}

@Composable
@ReadOnlyComposable
fun isTabletUi(): Boolean = LocalContext.current.isTabletUi()


// non depreciated APIs are only available from API 23
@Suppress("DEPRECATION")
fun Context.isConnected(): Boolean {
    val connectivityManager = getSystemService<ConnectivityManager>()!!
    val networkInfo: NetworkInfo? = connectivityManager.activeNetworkInfo

    return networkInfo?.isConnected == true
}