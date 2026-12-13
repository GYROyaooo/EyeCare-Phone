package com.gyroyaooo.eyecare.ui.settings.pages

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.EyeCareDataStore
import com.gyroyaooo.eyecare.data.EyeCareRepository
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsRow
import com.gyroyaooo.eyecare.ui.settings.SettingsSection
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsDanger
import com.gyroyaooo.eyecare.util.TimerNotificationHelper
import com.gyroyaooo.eyecare.util.TimerScheduler
import kotlinx.coroutines.launch
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun DataManagementPage() {

    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showClearConfirm by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.dataMgmtClearLocal) },
            text = {
                Text(strings.dataMgmtClearMessage)
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val userId = SessionManager.requireUserId()
                        // Use the central cleanup service for consistent, complete cleanup
                        com.gyroyaooo.eyecare.data.UserSessionCleanupService(context)
                            .clearWellnessData(userId)
                        cleared = true
                        showClearConfirm = false
                        Toast.makeText(context, strings.dataMgmtCleared, Toast.LENGTH_SHORT).show()
                    }
                }) { Text(strings.dataMgmtClear, color = SettingsDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsSection(strings.dataMgmtCategories) {
            listOf(
                strings.dataMgmtScreenTime, strings.dataMgmtBreakRecords, strings.dataMgmtEyeExercises,
                strings.dataMgmtRiskAssessments, strings.dataMgmtReportHistory
            ).forEachIndexed { index, item ->
                SettingsRow(
                    Icons.Outlined.History, item,
                    if (cleared) strings.dataMgmtClearedTag else strings.dataMgmtActiveTag,
                    value = if (cleared) "0" else strings.dataMgmtActive,
                    onClick = {}, showDivider = index != 4
                )
            }
        }
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.dataMgmtDangerZone, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    strings.dataMgmtDangerDesc,
                    fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    shape = SmallButtonShape
                ) { Text(strings.dataMgmtClearAll, color = SettingsDanger) }
            }
        }
    }
}
