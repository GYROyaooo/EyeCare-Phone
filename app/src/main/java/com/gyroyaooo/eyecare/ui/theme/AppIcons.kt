package com.gyroyaooo.eyecare.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Microwave
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Centralized icon catalog mapping semantic names to Material Icons.
 * All screens reference AppIcons.* instead of raw emoji.
 */
object AppIcons {
    // === Navigation ===
    val Today: ImageVector get() = Icons.Rounded.Visibility
    val Plan: ImageVector get() = Icons.Rounded.CalendarMonth
    val Report: ImageVector get() = Icons.Rounded.BarChart
    val Premium: ImageVector get() = Icons.Rounded.WorkspacePremium

    // === Actions ===
    val Check: ImageVector get() = Icons.Rounded.Check
    val CheckFilled: ImageVector get() = Icons.Rounded.CheckCircle
    val Close: ImageVector get() = Icons.Rounded.Close
    val ArrowForward: ImageVector get() = Icons.AutoMirrored.Rounded.ArrowForward
    val ArrowBack: ImageVector get() = Icons.AutoMirrored.Rounded.ArrowBack
    val Add: ImageVector get() = Icons.Rounded.Add
    val Settings: ImageVector get() = Icons.Rounded.Settings
    val Refresh: ImageVector get() = Icons.Rounded.Refresh
    val Play: ImageVector get() = Icons.Rounded.PlayArrow
    val Share: ImageVector get() = Icons.Rounded.Share
    val ZoomIn: ImageVector get() = Icons.Rounded.ZoomIn

    // === Status / Risk ===
    val LowRisk: ImageVector get() = Icons.Rounded.Shield
    val MediumRisk: ImageVector get() = Icons.Rounded.Warning
    val HighRisk: ImageVector get() = Icons.Rounded.ErrorOutline
    val Error: ImageVector get() = Icons.Rounded.Error
    val Warning: ImageVector get() = Icons.Rounded.Warning
    val Info: ImageVector get() = Icons.Rounded.Info
    val Lock: ImageVector get() = Icons.Rounded.Lock
    val Star: ImageVector get() = Icons.Rounded.Star

    // === Tasks (replacing emoji) ===
    val Blink: ImageVector get() = Icons.Rounded.Opacity
    val NightDetox: ImageVector get() = Icons.Rounded.Bedtime
    val DarkMode: ImageVector get() = Icons.Rounded.DarkMode
    val LightMode: ImageVector get() = Icons.Rounded.LightMode
    val Distance: ImageVector get() = Icons.Rounded.Straighten
    val PalmHeat: ImageVector get() = Icons.Rounded.Spa
    val EyeStretch: ImageVector get() = Icons.AutoMirrored.Rounded.RotateRight
    val NaturalLight: ImageVector get() = Icons.Rounded.WbSunny
    val GazeExercise: ImageVector get() = Icons.Rounded.Visibility
    val Tip: ImageVector get() = Icons.Rounded.TipsAndUpdates

    // === Recommendations ===
    val Glasses: ImageVector get() = Icons.Rounded.Visibility
    val ScreenFilter: ImageVector get() = Icons.Rounded.Nightlight
    val SmartLight: ImageVector get() = Icons.Rounded.Lightbulb
    val Timer: ImageVector get() = Icons.Rounded.Visibility
    val EyeDrops: ImageVector get() = Icons.Rounded.WaterDrop
    val ScreenStand: ImageVector get() = Icons.Rounded.Height
    val FlickerGuide: ImageVector get() = Icons.Rounded.FlashOn
    val PhonePicks: ImageVector get() = Icons.Rounded.ZoomIn
    val DeskLamp: ImageVector get() = Icons.Rounded.Lightbulb
    val EyeMassage: ImageVector get() = Icons.Rounded.SelfImprovement
    val Nutrition: ImageVector get() = Icons.Rounded.Restaurant

    // === Knowledge ===
    val OledFlicker: ImageVector get() = Icons.Rounded.FlashOn
    val Rule202020: ImageVector get() = Icons.Rounded.Visibility
    val BlueLightSleep: ImageVector get() = Icons.Rounded.Bedtime
    val EyeMuscle: ImageVector get() = Icons.Rounded.FitnessCenter

    // === Report ===
    val ScreenTime: ImageVector get() = Icons.Rounded.WbSunny
    val Completed: ImageVector get() = Icons.Rounded.CheckCircle
    val BreakRate: ImageVector get() = Icons.Rounded.SelfImprovement
    val Points: ImageVector get() = Icons.Rounded.Star
    val LongestUsage: ImageVector get() = Icons.Rounded.Height
    val NightUsage: ImageVector get() = Icons.Rounded.Bedtime
    val Achievement: ImageVector get() = Icons.Rounded.Star

    // === Misc ===
    val EmptyState: ImageVector get() = Icons.Rounded.Mail
    val LumiDefault: ImageVector get() = Icons.Rounded.Visibility
    val LumiActive: ImageVector get() = Icons.Rounded.Visibility
    val LumiResting: ImageVector get() = Icons.Rounded.SelfImprovement
    val Crown: ImageVector get() = Icons.Rounded.WorkspacePremium
    val Stars: ImageVector get() = Icons.Rounded.Star
    val Shopping: ImageVector get() = Icons.Rounded.ShoppingCart
    val Person: ImageVector get() = Icons.Rounded.Person
    val Notifications: ImageVector get() = Icons.Rounded.Notifications
    val Chat: ImageVector get() = Icons.Rounded.QuestionAnswer
    val Logout: ImageVector get() = Icons.AutoMirrored.Rounded.Logout
    val MusicNote: ImageVector get() = Icons.Rounded.MusicNote

    // === Plan-specific ===
    val Book: ImageVector get() = Icons.AutoMirrored.Rounded.MenuBook
    val Monitor: ImageVector get() = Icons.Rounded.MonitorHeart
    val Target: ImageVector get() = Icons.Rounded.Visibility

    // === Badges ===
    val BadgeSeed: ImageVector get() = Icons.Rounded.SelfImprovement
    val BadgeSprout: ImageVector get() = Icons.Rounded.LocalFlorist
    val BadgeTree: ImageVector get() = Icons.Rounded.Park
    val BadgeStar: ImageVector get() = Icons.Rounded.Star
    val BadgeSuperStar: ImageVector get() = Icons.Rounded.Star

    // === Phone / Device ===
    val Phone: ImageVector get() = Icons.Rounded.PhoneAndroid
    val PhoneScreen: ImageVector get() = Icons.Rounded.PhoneAndroid
}

/**
 * Resolves a semantic icon name to the Material Icon.
 * Fallback: returns Star if name is unknown.
 */
fun resolveIcon(name: String): ImageVector = when (name) {
    "blink" -> AppIcons.Blink
    "night_detox" -> AppIcons.NightDetox
    "dark_mode" -> AppIcons.DarkMode
    "lighting" -> AppIcons.LightMode
    "distance" -> AppIcons.Distance
    "palm_heat" -> AppIcons.PalmHeat
    "eye_stretch" -> AppIcons.EyeStretch
    "natural_light" -> AppIcons.NaturalLight
    "gaze" -> AppIcons.GazeExercise
    "tip" -> AppIcons.Tip
    "glasses" -> AppIcons.Glasses
    "screen_filter" -> AppIcons.ScreenFilter
    "smart_light" -> AppIcons.SmartLight
    "timer" -> AppIcons.Timer
    "eye_drops" -> AppIcons.EyeDrops
    "screen_stand" -> AppIcons.ScreenStand
    "flicker_guide" -> AppIcons.FlickerGuide
    "phone_picks" -> AppIcons.PhonePicks
    "desk_lamp" -> AppIcons.DeskLamp
    "eye_massage" -> AppIcons.EyeMassage
    "nutrition" -> AppIcons.Nutrition
    "shield" -> AppIcons.LowRisk
    "warning" -> AppIcons.MediumRisk
    "error" -> AppIcons.HighRisk
    "target" -> AppIcons.Target
    "phone" -> AppIcons.Phone
    "badge_seed" -> AppIcons.BadgeSeed
    "badge_sprout" -> AppIcons.BadgeSprout
    "badge_tree" -> AppIcons.BadgeTree
    "badge_star" -> AppIcons.BadgeStar
    "badge_super_star" -> AppIcons.BadgeSuperStar
    "oled_flicker" -> AppIcons.OledFlicker
    "rule_202020" -> AppIcons.Rule202020
    "blue_light_sleep" -> AppIcons.BlueLightSleep
    "eye_muscle" -> AppIcons.EyeMuscle
    "completed" -> AppIcons.Completed
    "chart" -> AppIcons.Report
    "achievement" -> AppIcons.Achievement
    "headphones" -> AppIcons.MusicNote
    "music" -> AppIcons.MusicNote
    "bell" -> AppIcons.Notifications
    "cancel" -> AppIcons.Close
    "book" -> AppIcons.Book
    "visibility" -> AppIcons.GazeExercise
    "spa" -> AppIcons.PalmHeat
    "fitness_center" -> AppIcons.EyeMuscle
    "screen_protector" -> AppIcons.ScreenFilter
    else -> AppIcons.Star
}

/**
 * Resolves icon color by risk level enum.
 */
fun riskIconColor(level: com.gyroyaooo.eyecare.data.HabitRiskLevel): Color = when (level) {
    com.gyroyaooo.eyecare.data.HabitRiskLevel.LOW -> Emerald
    com.gyroyaooo.eyecare.data.HabitRiskLevel.MEDIUM -> WarningAmber
    com.gyroyaooo.eyecare.data.HabitRiskLevel.HIGH -> DangerCoral
}

/**
 * Resolves icon by risk level enum.
 */
fun riskIcon(level: com.gyroyaooo.eyecare.data.HabitRiskLevel): ImageVector = when (level) {
    com.gyroyaooo.eyecare.data.HabitRiskLevel.LOW -> AppIcons.LowRisk
    com.gyroyaooo.eyecare.data.HabitRiskLevel.MEDIUM -> AppIcons.MediumRisk
    com.gyroyaooo.eyecare.data.HabitRiskLevel.HIGH -> AppIcons.HighRisk
}

/**
 * Compatibility adapter: resolves icon from a legacy or current risk label string.
 * Prefer [riskIcon(HabitRiskLevel)] for new code.
 */
fun riskIcon(riskLabel: String): ImageVector {
    val level = com.gyroyaooo.eyecare.data.parseHabitRiskLevel(riskLabel)
    return when (level) {
        com.gyroyaooo.eyecare.data.HabitRiskLevel.LOW -> AppIcons.LowRisk
        com.gyroyaooo.eyecare.data.HabitRiskLevel.MEDIUM -> AppIcons.MediumRisk
        com.gyroyaooo.eyecare.data.HabitRiskLevel.HIGH -> AppIcons.HighRisk
        null -> AppIcons.LowRisk
    }
}
