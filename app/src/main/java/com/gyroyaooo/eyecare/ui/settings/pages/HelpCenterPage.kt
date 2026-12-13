package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsDivider
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun HelpCenterPage() {

    val strings = LocalStrings.current
    var expanded by remember { mutableStateOf(strings.helpQ1) }
    val faq = listOf(
        strings.helpQ1 to strings.helpA1,
        strings.helpQ2 to strings.helpA2,
        strings.helpQ3 to strings.helpA3,
        strings.helpQ4 to strings.helpA4,
        strings.settingsSectionData to strings.helpSettingsDataAnswer,
        strings.helpQ5 to strings.helpA5
    )

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column {
                faq.forEachIndexed { index, item ->
                    Column(modifier = Modifier.clickable { expanded = item.first }.padding(14.dp)) {
                        Text(item.first, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                        if (expanded == item.first) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.second, fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp)
                        }
                    }
                    if (index != faq.lastIndex) HorizontalDivider(color = SettingsDivider)
                }
            }
        }
    }
}
