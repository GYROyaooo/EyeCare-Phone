package com.gyroyaooo.eyecare.ui.today.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.BottomSheetShape
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.DialogShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.theme.Gray400
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.WarningAmber
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozeBottomSheet(
    onStartRest: () -> Unit,
    onSnoozeLater: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetShape,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(DialogShape)
                    .background(EmeraldSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.LumiDefault,
                    contentDescription = strings.todayLumiCD,
                    modifier = Modifier.size(28.dp),
                    tint = Emerald
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                strings.todayTimeToRest,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                strings.todayGiveBreak,
                fontSize = 14.sp,
                color = Gray500
            )
            Spacer(modifier = Modifier.height(24.dp))

            SnoozeOption(
                icon = AppIcons.LumiDefault,
                title = strings.todayStartRest20s,
                subtitle = strings.todayFollow202020,
                color = Emerald,
                onClick = onStartRest
            )
            Spacer(modifier = Modifier.height(10.dp))
            SnoozeOption(
                icon = AppIcons.Refresh,
                title = strings.todayRemindIn10,
                subtitle = strings.todaySnoozeContinue,
                color = WarningAmber,
                onClick = onSnoozeLater
            )
            Spacer(modifier = Modifier.height(10.dp))
            SnoozeOption(
                icon = AppIcons.Close,
                title = strings.todaySkipBreak,
                subtitle = strings.todayGoToNext,
                color = Gray400,
                onClick = onSkip
            )
        }
    }
}

@Composable
fun SnoozeOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Gray50)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(SmallChipShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = color
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Gray900
            )
            Text(
                subtitle,
                fontSize = 12.sp,
                color = Gray500
            )
        }
    }
}
