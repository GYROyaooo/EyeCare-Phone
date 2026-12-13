package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.HEALTH_DISCLAIMER
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsGreenSurface
import com.gyroyaooo.eyecare.ui.settings.InfoLine
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun AboutPage() {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier.padding(top = 16.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(SettingsGreenSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(strings.todayBrandE, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SettingsAccent)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(strings.appName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettingsPrimaryText)
        Text(strings.appVersion, fontSize = 13.sp, color = SettingsSecondaryText)
        Spacer(modifier = Modifier.height(16.dp))
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    strings.aboutDescription,
                    fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.aboutHealthDisclaimer, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                Text(HEALTH_DISCLAIMER, fontSize = 12.sp, color = SettingsSecondaryText, lineHeight = 17.sp)
                InfoLine(Icons.AutoMirrored.Outlined.Article, "${strings.aboutTerms} — ${strings.settingsComingSoon}", SettingsAccent)
                InfoLine(Icons.Outlined.PrivacyTip, "${strings.aboutPrivacy} — ${strings.settingsComingSoon}", SettingsAccent)
                InfoLine(Icons.Outlined.Info, "${strings.aboutLicenses} — ${strings.settingsComingSoon}", SettingsAccent)
            }
        }
    }
}
