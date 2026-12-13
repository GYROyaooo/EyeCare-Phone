package com.gyroyaooo.eyecare.ui.settings.pages

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsGreenSurface
import com.gyroyaooo.eyecare.ui.settings.SettingsPageBackground
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun FeedbackPage() {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var type by remember { mutableStateOf("Bug") }
    var description by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    val valid = description.trim().length >= 10

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.feedbackType, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SettingsSecondaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(strings.feedbackBug, strings.feedbackFeature, strings.feedbackUsability).forEach { option ->
                        Text(
                            option,
                            fontSize = 12.sp,
                            color = if (type == option) SettingsAccent else SettingsSecondaryText,
                            modifier = Modifier
                                .clip(SmallChipShape)
                                .background(if (type == option) SettingsGreenSurface else SettingsPageBackground)
                                .clickable { type = option }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(500) },
                    label = { Text(strings.feedbackDescription) },
                    minLines = 6,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                    supportingText = { Text(strings.feedbackCharCount.replace("%d", description.length.toString())) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.take(80) },
                    label = { Text(strings.feedbackEmail) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        Toast.makeText(context, strings.feedbackAttachmentNote, Toast.LENGTH_SHORT).show()
                    },
                    shape = SmallButtonShape,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text(strings.feedbackScreenshot, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        submitting = true
                        submitted = true
                        submitting = false
                        Toast.makeText(context, strings.feedbackSavedLocal, Toast.LENGTH_SHORT).show()
                    },
                    enabled = valid && !submitting,
                    shape = SmallButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SettingsAccent),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (submitting) strings.feedbackSubmitting else strings.feedbackSubmit)
                }
                if (submitted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        strings.feedbackSavedLocal,
                        fontSize = 12.sp, color = SettingsSecondaryText
                    )
                }
            }
        }
    }
}
