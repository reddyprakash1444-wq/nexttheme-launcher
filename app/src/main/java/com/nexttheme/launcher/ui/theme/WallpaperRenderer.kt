package com.nexttheme.launcher.ui.theme

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.nexttheme.launcher.domain.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    customWallpaperPath: String?,
    modifier: Modifier = Modifier
) {
    when (preset) {
        WallpaperPreset.SYSTEM_WALLPAPER -> {
            // Transparent base lets Android's windowShowWallpaper=true display the device wallpaper.
            // A subtle gradient scrim preserves clock & icon label contrast.
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.24f),
                                Color.Black.copy(alpha = 0.08f),
                                Color.Black.copy(alpha = 0.28f)
                            )
                        )
                    )
            )
        }

        WallpaperPreset.CUSTOM_PHOTO -> {
            val loadedBitmap by produceState<ImageBitmap?>(
                initialValue = null,
                key1 = customWallpaperPath
            ) {
                value = if (customWallpaperPath.isNullOrBlank()) {
                    null
                } else {
                    withContext(Dispatchers.IO) {
                        decodeSampledBitmap(customWallpaperPath, maxDimension = 1600)
                    }
                }
            }

            if (loadedBitmap != null) {
                Box(modifier = modifier.fillMaxSize()) {
                    Image(
                        bitmap = loadedBitmap!!,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.26f),
                                        Color.Black.copy(alpha = 0.12f),
                                        Color.Black.copy(alpha = 0.34f)
                                    )
                                )
                            )
                    )
                }
            } else {
                ProceduralWallpaperCanvas(
                    preset = WallpaperPreset.AURORA_DUSK,
                    modifier = modifier
                )
            }
        }

        else -> {
            ProceduralWallpaperCanvas(preset = preset, modifier = modifier)
        }
    }
}

@Composable
fun ProceduralWallpaperCanvas(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (preset) {
            WallpaperPreset.AURORA_DUSK -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF070B19),
                            Color(0xFF0E1730),
                            Color(0xFF13223D)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x6638BDF8), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.24f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.22f, h * 0.24f),
                    radius = w * 0.85f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55818CF8), Color.Transparent),
                        center = Offset(w * 0.84f, h * 0.62f),
                        radius = w * 0.9f
                    ),
                    center = Offset(w * 0.84f, h * 0.62f),
                    radius = w * 0.9f
                )
            }

            WallpaperPreset.OBSIDIAN_SLATE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF090B0E),
                            Color(0xFF12161D),
                            Color(0xFF181D26)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3394A3B8), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.18f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.78f, h * 0.18f),
                    radius = w * 0.75f
                )
            }

            WallpaperPreset.WARM_PARCHMENT -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF6F1EA),
                            Color(0xFFEFE4D6),
                            Color(0xFFE4D3BE)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55F59E0B), Color.Transparent),
                        center = Offset(w * 0.80f, h * 0.22f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.80f, h * 0.22f),
                    radius = w * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x44FB7185), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.76f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.15f, h * 0.76f),
                    radius = w * 0.72f
                )
            }

            WallpaperPreset.MIST_DAYLIGHT -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEBF5FF),
                            Color(0xFFDCEEFB),
                            Color(0xFFCDE5F7)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x552DD4BF), Color.Transparent),
                        center = Offset(w * 0.20f, h * 0.30f),
                        radius = w * 0.80f
                    ),
                    center = Offset(w * 0.20f, h * 0.30f),
                    radius = w * 0.80f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x5560A5FA), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.78f),
                        radius = w * 0.80f
                    ),
                    center = Offset(w * 0.85f, h * 0.78f),
                    radius = w * 0.80f
                )
            }

            WallpaperPreset.EMERALD_NOCTURNE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF061614),
                            Color(0xFF0A2420),
                            Color(0xFF0D2E2A)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x5510B981), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.28f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.75f, h * 0.28f),
                    radius = w * 0.85f
                )
            }

            WallpaperPreset.SOLAR_CORAL -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B1026),
                            Color(0xFF2D1635),
                            Color(0xFF3E1C33)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66FB7185), Color.Transparent),
                        center = Offset(w * 0.72f, h * 0.26f),
                        radius = w * 0.80f
                    ),
                    center = Offset(w * 0.72f, h * 0.26f),
                    radius = w * 0.80f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x44FBBF24), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.75f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.22f, h * 0.75f),
                    radius = w * 0.75f
                )
            }

            WallpaperPreset.SYSTEM_WALLPAPER,
            WallpaperPreset.CUSTOM_PHOTO -> Unit
        }
    }
}

private fun decodeSampledBitmap(path: String, maxDimension: Int): ImageBitmap? {
    val file = File(path)
    if (!file.exists()) return null

    val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, boundsOptions)
    val maxSide = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
    var sampleSize = 1
    while (maxSide / sampleSize > maxDimension) {
        sampleSize *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return BitmapFactory.decodeFile(path, decodeOptions)?.asImageBitmap()
}
