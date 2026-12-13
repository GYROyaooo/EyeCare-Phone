package com.gyroyaooo.eyecare.ui.settings.pages

import android.media.AudioManager
import android.media.ToneGenerator
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsState
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.ChoiceRow
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun SoundPage(settings: SettingsState, onSave: (SettingsState) -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val tone = remember { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55) }
    DisposableEffect(Unit) { onDispose { tone.release() } }
    var selected by remember(settings) { mutableStateOf(settings.reminderSound) }
    val sounds = listOf(strings.soundDefault, strings.soundSoftBell, strings.soundGentleChime, strings.soundNature, strings.soundSilent)

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column {
                sounds.forEachIndexed { index, sound ->
                    ChoiceRow(sound, selected == sound, showDivider = index != sounds.lastIndex) {
                        selected = sound
                        if (sound != strings.soundSilent) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                        Toast.makeText(
                            context,
                            if (sound == strings.soundSilent) strings.soundSilentSelected else "${strings.soundPreview}: $sound",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = { onSave(settings.copy(reminderSound = selected)) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = SmallButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = SettingsAccent)
        ) {
            Text(strings.soundSave)
        }
    }
}
