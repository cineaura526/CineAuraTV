package com.cineaura.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cineaura.ui.settings.tv.TvSettingsMasterDetailScreen

@Composable
fun SettingsRootScreen(
    @Suppress("UNUSED_PARAMETER") onNavigateToPage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TvSettingsMasterDetailScreen(
        isEmbeddedInTab = true,
        modifier = modifier
    )
}
