package com.gyroyaooo.eyecare.ui.settings

data class SettingsOrder(
    val name: String,
    val id: String,
    val date: String,
    val amount: String,
    val status: String,
    val paymentStatus: String,
    val item: String
)

data class SettingsPointRecord(
    val date: String,
    val amount: String,
    val reason: String
)

val settingsPointRecords = listOf(
    SettingsPointRecord("2026-07-18", "+20", "Daily Eye Exercise"),
    SettingsPointRecord("2026-07-16", "+50", "Weekly Break Report"),
    SettingsPointRecord("2026-07-12", "-350", "Nature Sound Pack")
)

val settingsOrders = listOf(
    SettingsOrder("Premium Monthly", "EC-202607-1008", "2026-07-01", "$4.99", "Completed", "Paid", "Premium Monthly Plan"),
    SettingsOrder("Smart Desk Lamp", "EC-202606-0841", "2026-06-18", "$29.99", "Pending", "Awaiting payment", "Smart Desk Lamp"),
    SettingsOrder("Relaxation Sound Pack", "EC-202605-0314", "2026-05-12", "$0.00", "Refunded", "Refunded", "Custom Sound Pack"),
    SettingsOrder("Premium Yearly", "EC-202604-0227", "2026-04-03", "$39.99", "Cancelled", "Cancelled", "Premium Yearly Plan")
)
