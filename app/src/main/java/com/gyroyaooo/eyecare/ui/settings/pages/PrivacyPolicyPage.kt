package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsGreenSurface
import com.gyroyaooo.eyecare.ui.settings.PolicyBlock
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun PrivacyPolicyPage() {

    val strings = LocalStrings.current
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.settingsPrivacyPolicy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(SmallChipShape)
                            .background(SettingsGreenSurface)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(strings.settingsComingSoon, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SettingsAccent)
                    }
                }
                Text(
                    strings.privacyDraftNote,
                    fontSize = 12.sp, color = SettingsSecondaryText
                )
                PolicyBlock(
                    strings.privacyDataCollection,
                    strings.privacyDataCollectionText
                )
                PolicyBlock(
                    strings.privacyDataUsage,
                    strings.privacyDataUsageText
                )
                PolicyBlock(
                    strings.privacyDataStorage,
                    strings.privacyDataStorageText
                )
                PolicyBlock(
                    strings.privacyUserControls,
                    strings.privacyUserControlsText
                )
                PolicyBlock(
                    strings.privacyContact,
                    strings.privacyContactText
                )
            }
        }
    }
}
