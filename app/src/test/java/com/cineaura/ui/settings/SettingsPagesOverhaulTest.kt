package com.cineaura.ui.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cineaura.ui.settings.models.SettingsCategory
import com.cineaura.ui.settings.models.SettingsPage
import com.cineaura.ui.theme.Background
import com.cineaura.ui.theme.Dimens
import com.cineaura.ui.theme.CineAuraGlassTokens
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsPagesOverhaulTest {

    @Test
    fun testSettingsTokensMonochromeIntegrity() {
        assertEquals(Color(0xFF0B0B0F), Background)
        assertEquals(Color(0xFF0F1219), CineAuraGlassTokens.BaseDark)
        assertEquals(Color(0xFF0B0B0F), CineAuraGlassTokens.TextDark)
        assertEquals(0.75.dp, Dimens.HairlineWidth)
        assertEquals(0.75.dp, CineAuraGlassTokens.HairlineWidth)
        assertEquals(24.dp, CineAuraGlassTokens.BlurRadius)
        assertEquals(28.dp, CineAuraGlassTokens.RadiusDialog)
        assertEquals(28.dp, CineAuraGlassTokens.RadiusSheet)
        assertEquals(24.dp, CineAuraGlassTokens.RadiusPill)
    }

    @Test
    fun testSettingsPageTitlesReflectConciseRedesign() {
        assertEquals("Playback", SettingsPage.Playback.title)
        assertEquals("Appearance", SettingsPage.Appearance.title)
        assertEquals("Integrations", SettingsPage.Integrations.title)
        assertEquals("Storage & cache", SettingsPage.Storage.title)
        assertEquals("About CineAura", SettingsPage.About.title)
    }

    @Test
    fun testSettingsPageCategories() {
        assertEquals(SettingsCategory.General, SettingsPage.Playback.category)
        assertEquals(SettingsCategory.General, SettingsPage.Appearance.category)
        assertEquals(SettingsCategory.Ecosystem, SettingsPage.Integrations.category)
        assertEquals(SettingsCategory.Advanced, SettingsPage.Storage.category)
        assertEquals(SettingsCategory.About, SettingsPage.About.category)
    }

    @Test
    fun testSettingsTokensColorTransparencies() {
        assertEquals(0.96f, CineAuraGlassTokens.TextWhite96.alpha, 0.01f)
        assertEquals(0.82f, CineAuraGlassTokens.TextWhite82.alpha, 0.01f)
        assertEquals(0.72f, CineAuraGlassTokens.TextWhite72.alpha, 0.01f)
        assertEquals(0.64f, CineAuraGlassTokens.TextWhiteMuted.alpha, 0.01f)
        assertEquals(0.54f, CineAuraGlassTokens.TextWhite54.alpha, 0.01f)
        assertEquals(0.42f, CineAuraGlassTokens.TextWhite42.alpha, 0.01f)
        assertEquals(0.16f, CineAuraGlassTokens.HairlineBorder.alpha, 0.01f)
        assertEquals(0.10f, CineAuraGlassTokens.HairlineDivider.alpha, 0.01f)
    }

    @Test
    fun testTraktAndSimklClientEndpoints() {
        assertEquals("https://api.trakt.tv", com.cineaura.core.sync.trakt.TraktClient.BASE_URL)
        assertEquals("https://api.simkl.com", com.cineaura.core.sync.simkl.SimklClient.BASE_URL)
    }

    @Test
    fun testIntegrationDialogTokensAndGeometry() {
        assertEquals(28.dp, CineAuraGlassTokens.RadiusDialog)
        assertEquals(24.dp, CineAuraGlassTokens.BlurRadius)
        assertEquals(0.75.dp, CineAuraGlassTokens.HairlineWidth)
        assertEquals(0.65f, CineAuraGlassTokens.ScrimAlpha, 0.001f)
        assertEquals(Color(0xFF0F1219), CineAuraGlassTokens.BaseDark)
        assertEquals(Color(0xFF0B0B0F), CineAuraGlassTokens.TextDark)
    }
}
