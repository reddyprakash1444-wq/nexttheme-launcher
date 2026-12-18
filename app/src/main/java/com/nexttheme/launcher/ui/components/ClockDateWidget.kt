package com.nexttheme.launcher.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.nexttheme.launcher.domain.model.ClockStyleOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockDateWidget(
    use24HourClock: Boolean,
    clockStyle: ClockStyleOption,
    contentColor: Color,
    useTextShadow: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                currentTimeMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        currentTimeMillis = System.currentTimeMillis()
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    val dateObj = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val locale = Locale.getDefault()

    val timePattern = if (use24HourClock) "HH:mm" else "h:mm"
    val amPmPattern = if (use24HourClock) "" else "a"
    val datePattern = "EEE, MMM d"

    val formattedTime = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, locale).format(dateObj)
    }
    val formattedAmPm = remember(currentTimeMillis, amPmPattern) {
        if (amPmPattern.isEmpty()) "" else SimpleDateFormat(amPmPattern, locale).format(dateObj)
    }
    val formattedDate = remember(currentTimeMillis) {
        SimpleDateFormat(datePattern, locale).format(dateObj)
    }

    val textShadow = if (useTextShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.40f),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
    } else {
        null
    }

    when (clockStyle) {
        ClockStyleOption.MODERN_STACKED -> {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-2).sp,
                            color = contentColor,
                            shadow = textShadow
                        )
                    )
                    if (formattedAmPm.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formattedAmPm,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = contentColor.copy(alpha = 0.80f),
                                shadow = textShadow
                            ),
                            modifier = Modifier.height(34.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor.copy(alpha = 0.86f),
                        shadow = textShadow
                    )
                )
            }
        }

        ClockStyleOption.COMPACT_INLINE -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            shadow = textShadow
                        )
                    )
                    if (formattedAmPm.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formattedAmPm,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 14.sp,
                                color = contentColor.copy(alpha = 0.80f),
                                shadow = textShadow
                            )
                        )
                    }
                }
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        color = contentColor.copy(alpha = 0.88f),
                        shadow = textShadow
                    )
                )
            }
        }

        ClockStyleOption.MINIMAL_LIGHT -> {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (formattedAmPm.isEmpty()) formattedTime else "$formattedTime $formattedAmPm",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = 1.sp,
                        color = contentColor,
                        shadow = textShadow
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formattedDate.uppercase(locale),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor.copy(alpha = 0.78f),
                        shadow = textShadow
                    )
                )
            }
        }
    }
}
