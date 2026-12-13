package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsState
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsGreenSurface
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun ProfilePage(settings: SettingsState, onSave: (SettingsState) -> Unit) {

    val strings = LocalStrings.current
    var name by remember(settings) { mutableStateOf(settings.displayName) }
    var gender by remember(settings) { mutableStateOf(settings.gender) }
    var birthDate by remember(settings) { mutableStateOf(settings.birthDate) }
    val changed = name.trim() != settings.displayName || gender.trim() != settings.gender || birthDate.trim() != settings.birthDate
    val valid = name.trim().length >= 2

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(58.dp).clip(CircleShape).background(SettingsGreenSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(name.take(1).uppercase(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettingsAccent)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        strings.profilePhotoNote,
                        fontSize = 13.sp,
                        color = SettingsSecondaryText,
                        lineHeight = 19.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.registerDisplayName) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = settings.email,
                    onValueChange = {},
                    label = { Text(strings.profileEmail) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = false,
                    supportingText = { Text(strings.profileEmailNote) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = { Text(strings.profileGender) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text(strings.profileDob) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                onSave(
                    settings.copy(
                        displayName = name.trim(),
                        gender = gender.trim(),
                        birthDate = birthDate.trim()
                    )
                )
            },
            enabled = changed && valid,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = SmallButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = SettingsAccent)
        ) {
            Text(strings.profileSave, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
