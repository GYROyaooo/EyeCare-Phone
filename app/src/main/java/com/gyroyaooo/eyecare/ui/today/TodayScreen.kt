package com.gyroyaooo.eyecare.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.today.components.AssessmentSection
import com.gyroyaooo.eyecare.ui.today.components.HeaderSection
import com.gyroyaooo.eyecare.ui.today.components.PointsAnimationOverlay
import com.gyroyaooo.eyecare.ui.today.components.StreakSection
import com.gyroyaooo.eyecare.ui.today.components.TaskSection
import com.gyroyaooo.eyecare.ui.today.components.TimerSection
import com.gyroyaooo.eyecare.ui.today.components.UsagePermissionCard
import com.gyroyaooo.eyecare.ui.today.dialogs.AssessmentDialog
import com.gyroyaooo.eyecare.ui.today.dialogs.DisclaimerDialog
import com.gyroyaooo.eyecare.ui.today.dialogs.DurationPickerBottomSheet
import com.gyroyaooo.eyecare.ui.today.dialogs.RestOverlay
import com.gyroyaooo.eyecare.ui.today.dialogs.TaskDetailDialog
import com.gyroyaooo.eyecare.util.TimerNotificationHelper
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

// Lumi glow colors
private val LumiGlow = Color(0xFF10B981)
private val LumiGlowBright = Color(0xFF34D399)

@Composable
fun TodayScreen(
    viewModel: TodayViewModel = viewModel(key = "today-${SessionManager.getUserId()}"),
    onRequestNotificationPermission: (() -> Unit, () -> Unit) -> Unit = { onGranted, _ -> onGranted() }
) {

    val strings = LocalStrings.current
    var showForegroundOnlyDialog by remember { mutableStateOf(false) }
    val timerPhase by viewModel.timerPhase.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val totalSeconds by viewModel.totalSeconds.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val screenTime by viewModel.screenTime.collectAsState()
    val completionRate by viewModel.completionRate.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val isCheckedIn by viewModel.isCheckedIn.collectAsState()
    val badges by viewModel.badges.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val showRest by viewModel.showRest.collectAsState()
    val restSeconds by viewModel.restSeconds.collectAsState()
    val pointsAnimation by viewModel.pointsAnimation.collectAsState()
    val hasUsagePermission by viewModel.hasUsagePermission.collectAsState()
    val showAssessment by viewModel.showAssessment.collectAsState()
    val showDisclaimer by viewModel.showDisclaimer.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val answers by viewModel.answers.collectAsState()
    val assessmentResult by viewModel.assessmentResult.collectAsState()
    val riskLevel by viewModel.riskLevel.collectAsState()
    val showTaskDetail by viewModel.showTaskDetail.collectAsState()
    val taskDetailTemplate by viewModel.taskDetailTemplate.collectAsState()
    val taskDetailCompleted by viewModel.taskDetailCompleted.collectAsState()
    val taskTimerSeconds by viewModel.taskTimerSeconds.collectAsState()
    val showDurationPicker by viewModel.showDurationPicker.collectAsState()
    val customDurationSeconds by viewModel.customDurationSeconds.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.reloadAssessment()
        viewModel.refreshTasks()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadAssessment()
                viewModel.refreshTasks()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifRestRequested by TimerNotificationHelper.notificationRestRequested.collectAsState()
    LaunchedEffect(notifRestRequested) {
        if (notifRestRequested != null) {
            viewModel.startRest()
            TimerNotificationHelper.consumeNotificationRestRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Gray50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection(screenTime = screenTime, completionRate = completionRate)

            Spacer(modifier = Modifier.height(2.dp))

            if (!hasUsagePermission) {
                UsagePermissionCard(onGrant = viewModel::openUsagePermissionSettings)
                Spacer(modifier = Modifier.height(2.dp))
            }

            TimerSection(
                timerPhase = timerPhase,
                remainingSeconds = remainingSeconds,
                totalSeconds = totalSeconds,
                customDurationSeconds = customDurationSeconds,
                riskLevel = riskLevel,
                onStart = {
                    onRequestNotificationPermission(
                        { viewModel.startTimer() },
                        { showForegroundOnlyDialog = true }
                    )
                },
                onPause = viewModel::pauseTimer,
                onCancel = viewModel::cancelTimer,
                onSettingsClick = viewModel::openDurationPicker
            )

            Spacer(modifier = Modifier.height(4.dp))

            StreakSection(
                streakDays = streakDays,
                isCheckedIn = isCheckedIn,
                badges = badges,
                onCheckIn = viewModel::checkIn
            )

            Spacer(modifier = Modifier.height(4.dp))

            TaskSection(
                tasks = tasks,
                onFixedClick = { viewModel.completeTask("1") },
                onRandomClick = { viewModel.openRandomTaskDetail() }
            )

            Spacer(modifier = Modifier.height(4.dp))

            AssessmentSection(
                riskLevel = riskLevel,
                onStart = { viewModel.startAssessment() }
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        if (showRest) {
            RestOverlay(restSeconds = restSeconds)
        }

        val displayText = when (pointsAnimation) {
            "Complete a focus session for this" -> strings.todayCompleteFocusSession
            else -> pointsAnimation
        }
        PointsAnimationOverlay(text = displayText, onDismiss = viewModel::dismissPointsAnimation)

        if (showDisclaimer) {
            DisclaimerDialog(
                onAccept = viewModel::acceptDisclaimer,
                onDismiss = viewModel::dismissDisclaimer
            )
        }

        if (showAssessment) {
            AssessmentDialog(
                questions = viewModel.assessmentQuestions,
                currentIndex = currentQuestionIndex,
                answers = answers,
                result = assessmentResult,
                onSelectAnswer = viewModel::selectAnswer,
                onPrevious = viewModel::previousQuestion,
                onDismiss = viewModel::dismissAssessment
            )
        }

        if (showTaskDetail && taskDetailTemplate != null) {
            TaskDetailDialog(
                template = taskDetailTemplate!!,
                timerSeconds = taskTimerSeconds,
                isCompleted = taskDetailCompleted,
                onStartTimer = viewModel::startTaskTimer,
                onComplete = viewModel::completeRandomTask,
                onClose = viewModel::closeTaskDetail
            )
        }

        if (showDurationPicker) {
            DurationPickerBottomSheet(
                riskLevel = riskLevel,
                customDurationSeconds = customDurationSeconds,
                onSelectPreset = viewModel::setCustomDuration,
                onResetDefault = viewModel::resetToDefaultDuration,
                onDismiss = viewModel::closeDurationPicker
            )
        }

        if (showForegroundOnlyDialog) {
            AlertDialog(
                onDismissRequest = { showForegroundOnlyDialog = false },
                title = { Text(strings.todayBgNotifUnavailable) },
                text = {
                    Text(strings.todayContinueInApp)
                },
                confirmButton = {
                    TextButton(onClick = {
                        showForegroundOnlyDialog = false
                        viewModel.startTimer()
                    }) { Text(strings.todayUseForegroundOnly) }
                },
                dismissButton = {
                    TextButton(onClick = { showForegroundOnlyDialog = false }) { Text(strings.cancel) }
                }
            )
        }
    }
}
