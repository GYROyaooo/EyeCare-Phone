package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.UserInfo
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.InfoLine
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun MembershipPage(userInfo: UserInfo, onManageMembership: () -> Unit) {
    val strings = LocalStrings.current
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.membershipCurrentPlan, fontSize = 13.sp, color = SettingsSecondaryText)
                Spacer(modifier = Modifier.height(6.dp))
                Text(userInfo.membershipType, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SettingsPrimaryText)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (userInfo.isPremium) strings.membershipPreviewNote
                    else strings.membershipUnavailable,
                    fontSize = 13.sp,
                    color = SettingsSecondaryText
                )
                Spacer(modifier = Modifier.height(14.dp))
                listOf(
                    strings.membershipBenefit1,
                    strings.membershipBenefit2,
                    strings.membershipBenefit3
                ).forEach {
                    InfoLine(Icons.Outlined.WorkspacePremium, it, SettingsAccent)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onManageMembership,
                    modifier = Modifier.fillMaxWidth(),
                    shape = SmallButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SettingsAccent)
                ) {
                    Text(if (userInfo.isPremium) strings.membershipManage else strings.membershipUpgrade)
                }
            }
        }
    }
}
