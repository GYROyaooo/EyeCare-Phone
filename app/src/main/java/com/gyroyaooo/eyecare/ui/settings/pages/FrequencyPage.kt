package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsState
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.ChoiceRow
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun FrequencyPage(settings: SettingsState, onSave: (SettingsState) -> Unit) {
    val strings = LocalStrings.current
    var selected by remember(settings) { mutableStateOf(settings.reminderFrequency) }
    var custom by remember(settings) { mutableStateOf(settings.customFrequency) }
    val options = listOf(
        strings.freqEvery20Min, strings.freqEvery25Min, strings.freqEvery30Min,
        strings.freqEvery45Min, strings.freqEvery60Min, strings.freqCustomOption
    )
    val customMinutes = custom.toIntOrNull()
    val valid = selected != strings.freqCustomOption || (customMinutes != null && customMinutes in 10..120)

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column {
                options.forEachIndexed { index, option ->
                    ChoiceRow(option, selected == option, showDivider = index != options.lastIndex) {
                        selected = option
                    }
                }
            }
        }
        if (selected == strings.freqCustomOption) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = custom,
                onValueChange = { custom = it.filter(Char::isDigit).take(3) },
                label = { Text(strings.frequencyCustomMinLabel) },
                isError = !valid,
                supportingText = { if (!valid) Text(strings.frequencyCustomHintError) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                onSave(
                    settings.copy(
                        reminderFrequency = if (selected == strings.freqCustomOption) strings.freqEveryCustomFormat.replace("%s", custom) else selected,
                        customFrequency = custom
                    )
                )
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = SmallButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = SettingsAccent)
        ) {
            Text(strings.frequencySave)
        }
    }
}
