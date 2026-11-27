package com.qinplus.qinaerial.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.qinplus.qinaerial.data.AppInfo
import com.qinplus.qinaerial.ui.theme.AppIcons
import com.qinplus.qinaerial.ui.theme.SmoothCornerShape
import com.qinplus.qinaerial.ui.theme.adaptiveIconColorFilter

@Composable
fun AppIconView(
    app: AppInfo,
    sizeDp: Int,
    clearGlassStyle: Boolean,
    isDark: Boolean
) {
    val shape = SmoothCornerShape((sizeDp * 0.26f).dp, smoothness = 0.6f)
    val glassBg = if (isDark) {
        Brush.linearGradient(listOf(Color(0x4AFFFFFF), Color(0x18FFFFFF)))
    } else {
        Brush.linearGradient(listOf(Color(0xE6FFFFFF), Color(0x99E2E8F0)))
    }
    val borderCol = if (isDark) Color(0x66FFFFFF) else Color(0xF0FFFFFF)

    val customImg = remember(app.customIconBitmap) { app.customIconBitmap?.asImageBitmap() }
    val sysImg = remember(app.icon) {
        runCatching { app.icon?.toBitmap(width = 96, height = 96)?.asImageBitmap() }.getOrNull()
    }
    val bmp = customImg ?: sysImg

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(shape)
            .then(
                if (clearGlassStyle && customImg == null) {
                    Modifier
                        .background(glassBg)
                        .border(1.dp, borderCol, shape)
                        .padding(4.dp)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            val iconFilter = remember(isDark) { adaptiveIconColorFilter(isDark) }
            Image(
                bitmap = bmp,
                contentDescription = app.displayLabel,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                colorFilter = iconFilter,
                modifier = Modifier
                    .size(sizeDp.dp)
                    .clip(SmoothCornerShape((sizeDp * 0.22f).dp, smoothness = 0.6f))
            )
        } else {
            Icon(
                imageVector = AppIcons.Apps,
                contentDescription = app.displayLabel,
                tint = Color.White,
                modifier = Modifier.size((sizeDp * 0.55f).dp)
            )
        }
    }
}
