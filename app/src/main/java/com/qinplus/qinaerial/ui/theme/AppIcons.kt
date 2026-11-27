package com.qinplus.qinaerial.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 极简自绘矢量图标集，彻底替代 25MB+ 的 material-icons-extended，让正式包压缩到 3-6MB。
 */
object AppIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    val Apps: ImageVector by lazy {
        icon("Apps") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 4f); lineTo(8f, 4f); lineTo(8f, 8f); lineTo(4f, 8f); close()
                moveTo(10f, 4f); lineTo(14f, 4f); lineTo(14f, 8f); lineTo(10f, 8f); close()
                moveTo(16f, 4f); lineTo(20f, 4f); lineTo(20f, 8f); lineTo(16f, 8f); close()
                moveTo(4f, 10f); lineTo(8f, 10f); lineTo(8f, 14f); lineTo(4f, 14f); close()
                moveTo(10f, 10f); lineTo(14f, 10f); lineTo(14f, 14f); lineTo(10f, 14f); close()
                moveTo(16f, 10f); lineTo(20f, 10f); lineTo(20f, 14f); lineTo(16f, 14f); close()
                moveTo(4f, 16f); lineTo(8f, 16f); lineTo(8f, 20f); lineTo(4f, 20f); close()
                moveTo(10f, 16f); lineTo(14f, 16f); lineTo(14f, 20f); lineTo(10f, 20f); close()
                moveTo(16f, 16f); lineTo(20f, 16f); lineTo(20f, 20f); lineTo(16f, 20f); close()
            }
        }
    }

    val QrCode: ImageVector by lazy {
        icon("QrCode") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 3f); lineTo(10f, 3f); lineTo(10f, 10f); lineTo(3f, 10f); close()
                moveTo(5f, 5f); lineTo(5f, 8f); lineTo(8f, 8f); lineTo(8f, 5f); close()
                moveTo(14f, 3f); lineTo(21f, 3f); lineTo(21f, 10f); lineTo(14f, 10f); close()
                moveTo(16f, 5f); lineTo(16f, 8f); lineTo(19f, 8f); lineTo(19f, 5f); close()
                moveTo(3f, 14f); lineTo(10f, 14f); lineTo(10f, 21f); lineTo(3f, 21f); close()
                moveTo(5f, 16f); lineTo(5f, 19f); lineTo(8f, 19f); lineTo(8f, 16f); close()
                moveTo(14f, 14f); lineTo(17f, 14f); lineTo(17f, 17f); lineTo(14f, 17f); close()
                moveTo(18f, 18f); lineTo(21f, 18f); lineTo(21f, 21f); lineTo(18f, 21f); close()
                moveTo(14f, 19f); lineTo(17f, 19f); lineTo(17f, 21f); lineTo(14f, 21f); close()
                moveTo(19f, 14f); lineTo(21f, 14f); lineTo(21f, 17f); lineTo(19f, 17f); close()
            }
        }
    }

    val Map: ImageVector by lazy {
        icon("Map") {
            path(fill = SolidColor(Color.White)) {
                moveTo(15f, 5.1f); lineTo(9f, 3f); lineTo(3f, 5.1f); lineTo(3f, 20.4f)
                lineTo(9f, 18.3f); lineTo(15f, 20.4f); lineTo(21f, 18.3f); lineTo(21f, 3f)
                lineTo(15f, 5.1f); close()
                moveTo(15f, 18.4f); lineTo(9f, 16.3f); lineTo(9f, 5.1f); lineTo(15f, 7.2f); close()
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 9f, 9f)
                curveTo(21f, 11.5f, 20.9f, 11f, 20.8f, 10.6f)
                arcToRelative(7f, 7f, 0f, false, true, -7.4f, -7.4f)
                curveTo(13f, 3.1f, 12.5f, 3f, 12f, 3f)
                close()
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7f)
                arcToRelative(5f, 5f, 0f, true, false, 0f, 10f)
                arcToRelative(5f, 5f, 0f, true, false, 0f, -10f)
                close()
                moveTo(11f, 1f); lineTo(13f, 1f); lineTo(13f, 4f); lineTo(11f, 4f); close()
                moveTo(11f, 20f); lineTo(13f, 20f); lineTo(13f, 23f); lineTo(11f, 23f); close()
                moveTo(1f, 11f); lineTo(4f, 11f); lineTo(4f, 13f); lineTo(1f, 13f); close()
                moveTo(20f, 11f); lineTo(23f, 11f); lineTo(23f, 13f); lineTo(20f, 13f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 5f); lineTo(10f, 5f); lineTo(10f, 19f); lineTo(6f, 19f); close()
                moveTo(14f, 5f); lineTo(18f, 5f); lineTo(18f, 19f); lineTo(14f, 19f); close()
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        icon("SkipPrevious") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 6f); lineTo(8f, 6f); lineTo(8f, 18f); lineTo(6f, 18f); close()
                moveTo(9.5f, 12f); lineTo(18f, 6f); lineTo(18f, 18f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon("SkipNext") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
                moveTo(16f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(16f, 18f); close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        icon("MusicNote") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f); lineTo(12f, 13.55f)
                arcToRelative(4f, 4f, 0f, true, false, 2f, 3.45f)
                lineTo(14f, 7f); lineTo(18f, 7f); lineTo(18f, 3f); close()
            }
        }
    }

    val Car: ImageVector by lazy {
        icon("Car") {
            path(fill = SolidColor(Color.White)) {
                moveTo(5f, 11f); lineTo(6.5f, 6.5f); lineTo(17.5f, 6.5f); lineTo(19f, 11f)
                lineTo(20f, 11f); lineTo(20f, 17f); lineTo(18f, 17f); lineTo(18f, 15.5f)
                lineTo(6f, 15.5f); lineTo(6f, 17f); lineTo(4f, 17f); lineTo(4f, 11f); close()
                moveTo(7.5f, 8f); lineTo(6.5f, 11f); lineTo(17.5f, 11f); lineTo(16.5f, 8f); close()
            }
        }
    }

    val Work: ImageVector by lazy {
        icon("Work") {
            path(fill = SolidColor(Color.White)) {
                moveTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 6f); lineTo(20f, 6f)
                lineTo(20f, 20f); lineTo(4f, 20f); lineTo(4f, 6f); lineTo(9f, 6f); close()
                moveTo(10.5f, 6f); lineTo(13.5f, 6f); lineTo(13.5f, 5.5f); lineTo(10.5f, 5.5f); close()
            }
        }
    }

    val Bolt: ImageVector by lazy {
        icon("Bolt") {
            path(fill = SolidColor(Color.White)) {
                moveTo(13f, 2f); lineTo(4f, 14f); lineTo(11f, 14f); lineTo(10f, 22f)
                lineTo(20f, 10f); lineTo(13f, 10f); close()
            }
        }
    }
}
