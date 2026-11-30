package com.zc.phonoplayer.core.designsystem.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * Generated stand-in album covers for previews and the gallery, redrawn from
 * the canvas's CSS art. Real covers come from Coil later.
 */
internal enum class PreviewArt {
    /** "Lunar Bloom": two moons on a night gradient (`.a1`). */
    LunarBloom,

    /** "Copper Lines": diagonal copper stripes (`.a2`). */
    CopperLines,

    /** "Coastline": sea, horizon and a pale sun (`.a3`). */
    Coastline,
    ;

    val painter: Painter by lazy { PreviewArtPainter(this) }

    companion object {
        /**
         * Sample art for an artwork URI in previews, the same for the same
         * URI. Some URIs get none, to preview the blank-label Record too.
         */
        fun forKey(key: String): PreviewArt? = entries.getOrNull(Math.floorMod(key.hashCode(), entries.size + 1))
    }
}

private class PreviewArtPainter(private val art: PreviewArt) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        when (art) {
            PreviewArt.LunarBloom -> {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF1C2150), Color(0xFF45307A)),
                        start = Offset(size.width * 0.29f, 0f),
                        end = Offset(size.width * 0.71f, size.height),
                    ),
                )
                drawCircle(Color(0xFFF4DCC6), radius = size.minDimension * 0.17f, center = point(0.34f, 0.34f))
                drawCircle(Color(0xFFC8467C), radius = size.minDimension * 0.27f, center = point(0.66f, 0.68f))
            }

            PreviewArt.CopperLines -> {
                val stripe = size.minDimension * 0.22f
                drawRect(
                    Brush.linearGradient(
                        0f to Color(0xFFB8612A),
                        0.5f to Color(0xFFB8612A),
                        0.5f to Color(0xFFE39B4C),
                        1f to Color(0xFFE39B4C),
                        start = Offset.Zero,
                        end = Offset(stripe * 0.707f, stripe * 0.707f),
                        tileMode = TileMode.Repeated,
                    ),
                )
                drawCircle(Color(0xFF2B150A), radius = size.minDimension * 0.20f)
            }

            PreviewArt.Coastline -> {
                drawRect(
                    Brush.verticalGradient(
                        0f to Color(0xFFA6DAD3),
                        0.46f to Color(0xFFA6DAD3),
                        0.46f to Color(0xFF2F7E85),
                        0.68f to Color(0xFF2F7E85),
                        0.68f to Color(0xFF123943),
                        1f to Color(0xFF123943),
                    ),
                )
                drawCircle(Color(0xFFFFE6B0), radius = size.minDimension * 0.12f, center = point(0.68f, 0.36f))
            }
        }
    }

    private fun DrawScope.point(x: Float, y: Float) = Offset(size.width * x, size.height * y)
}

/** Theme plus a background-colored surface, for previews. */
@Composable
internal fun PhonoPreviewSurface(content: @Composable () -> Unit) {
    PhonoplayerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(Modifier.padding(16.dp)) { content() }
        }
    }
}
