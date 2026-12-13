package com.gyroyaooo.eyecare.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// Consistent shape tokens matching design spec
val CardShape @Composable get() = RoundedCornerShape(24.dp)
val ButtonShape @Composable get() = RoundedCornerShape(22.dp)
val SmallButtonShape @Composable get() = RoundedCornerShape(10.dp)
val BottomSheetShape @Composable get() = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val DialogShape @Composable get() = RoundedCornerShape(28.dp)
val ChipShape @Composable get() = RoundedCornerShape(8.dp)
val IconContainerShape @Composable get() = RoundedCornerShape(12.dp)
val SmallChipShape @Composable get() = RoundedCornerShape(14.dp)
val ProgressTrackShape @Composable get() = RoundedCornerShape(3.dp)
val TimelineDotShape @Composable get() = RoundedCornerShape(14.dp)
