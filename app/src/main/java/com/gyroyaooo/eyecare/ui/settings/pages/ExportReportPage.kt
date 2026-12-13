package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsRow
import com.gyroyaooo.eyecare.ui.settings.SettingsSection
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.ChoiceRow
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun ExportReportPage() {

    val strings = LocalStrings.current
    var range by remember { mutableStateOf(strings.exportLast30) }
    var period by remember { mutableStateOf(strings.exportMonthly) }
    var format by remember { mutableStateOf(strings.exportPdf) }
    var customStart by remember { mutableStateOf("2026-07-01") }
    var customEnd by remember { mutableStateOf("2026-07-19") }
    var choosing by remember { mutableStateOf<String?>(null) }
    val customValid = range != strings.exportCustom || (customStart.isNotBlank() && customEnd.isNotBlank() && customStart <= customEnd)

    choosing?.let { type ->
        val options = when (type) {
            strings.exportDateRange -> listOf(strings.exportLast7, strings.exportLast30, strings.exportLast3Months, strings.exportCustom)
            strings.exportReportPeriod -> listOf(strings.exportDaily, strings.exportWeekly, strings.exportMonthly, strings.exportYearly)
            else -> listOf(strings.exportPdf, strings.exportCsv)
        }
        AlertDialog(
            onDismissRequest = { choosing = null },
            title = { Text(type, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    options.forEach { option ->
                        ChoiceRow(
                            title = option,
                            selected = when (type) {
                                strings.exportDateRange -> range == option
                                strings.exportReportPeriod -> period == option
                                else -> format == option
                            },
                            showDivider = option != options.last()
                        ) {
                            when (type) {
                                strings.exportDateRange -> range = option
                                strings.exportReportPeriod -> period = option
                                else -> format = option
                            }
                            choosing = null
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsSection(strings.exportOptions) {
            SettingsRow(Icons.Outlined.Schedule, strings.exportDateRange, strings.exportDateRangeDesc, value = range, onClick = { choosing = strings.exportDateRange })
            SettingsRow(Icons.AutoMirrored.Outlined.Article, strings.exportReportPeriod, strings.exportReportPeriodDesc, value = period, onClick = { choosing = strings.exportReportPeriod })
            SettingsRow(Icons.Outlined.FileDownload, strings.exportFileFormat, strings.exportFileFormatDesc, value = format, onClick = { choosing = strings.exportFileFormat }, showDivider = false)
        }
        if (range == strings.exportCustom) {
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.exportCustomRange, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = customStart, onValueChange = { customStart = it.take(10) }, label = { Text(strings.exportStartDate) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = customEnd, onValueChange = { customEnd = it.take(10) }, label = { Text(strings.exportEndDate) }, singleLine = true, isError = !customValid, supportingText = { if (!customValid) Text(strings.exportEndAfterStart) }, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.exportPreview, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                Spacer(modifier = Modifier.height(6.dp))
                Text("${strings.exportRange}: $range  ·  ${strings.exportPeriod}: $period  ·  ${strings.exportFormat}: $format", fontSize = 13.sp, color = SettingsPrimaryText, lineHeight = 19.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.exportNotAvailable, fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {}, enabled = false, shape = SmallButtonShape, colors = ButtonDefaults.buttonColors(containerColor = SettingsSecondaryText), modifier = Modifier.fillMaxWidth()) {
                    Text(strings.settingsComingSoon)
                }
            }
        }
    }
}
