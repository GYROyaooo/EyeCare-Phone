package com.example.eyecare.ui.settings.pages

import androidx.compose.runtime.Composable
import com.example.eyecare.ui.settings.SimpleListPage
import com.example.eyecare.ui.settings.ListRecord
import com.example.eyecare.ui.settings.settingsPointRecords
import com.example.eyecare.ui.i18n.LocalStrings
import com.example.eyecare.ui.i18n.translatePointReason

@Composable
fun PointsHistoryPage() {
    val strings = LocalStrings.current
    SimpleListPage(strings.pointsHistoryTitleLabel, strings.pointsHistorySubtitleLabel) {
        settingsPointRecords.forEach { record ->
            ListRecord(
                title = translatePointReason(record.reason, strings),
                subtitle = record.date,
                trailing = record.amount,
                positive = record.amount.startsWith("+")
            )
        }
    }
}
