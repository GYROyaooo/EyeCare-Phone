package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray100
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.today.TodayTask
import com.gyroyaooo.eyecare.ui.today.TaskType
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateTaskContent

@Composable
fun TaskSection(
    tasks: List<TodayTask>,
    onFixedClick: () -> Unit,
    onRandomClick: () -> Unit
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            strings.todayTasksTitle,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Gray900
        )
        tasks.forEach { task ->
            TaskCard(task = task, onClick = {
                if (task.id == "random") onRandomClick() else onFixedClick()
            })
        }
    }
}

@Composable
fun TaskCard(task: TodayTask, onClick: () -> Unit) {

    val strings = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(IconContainerShape)
                    .background(EmeraldSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = resolveIcon(task.icon),
                    contentDescription = task.title,
                    modifier = Modifier.size(16.dp),
                    tint = Emerald
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    translateTaskContent(task.title, strings),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Gray900
                )
                if (task.subtitle.isNotEmpty()) {
                    Text(
                        translateTaskContent(task.subtitle, strings),
                        fontSize = 10.sp,
                        color = Gray500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            when (task.type) {
                TaskType.PROGRESS -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${task.current}/${task.target}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { task.current.toFloat() / task.target.toFloat() },
                            modifier = Modifier
                                .width(52.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Emerald,
                            trackColor = Gray100
                        )
                    }
                }
                TaskType.CHECKBOX -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(SmallChipShape)
                            .background(
                                if (task.current >= task.target) Emerald
                                else Gray100
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.current >= task.target) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = strings.done,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        }
                    }
                }
                TaskType.NAVIGATION -> {
                    Icon(
                        imageVector = AppIcons.ArrowForward,
                        contentDescription = strings.todayGoCD,
                        modifier = Modifier.size(18.dp),
                        tint = Emerald
                    )
                }
            }
        }
    }
}
