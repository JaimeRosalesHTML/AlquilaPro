package com.jaimerosales.alquilapro.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sign

// Anything under 5 degrees is ignored so normal hand shake doesn't move the list
private const val DEAD_ZONE_DEGREES = 5f

// Pixels scrolled per frame for each degree past the dead zone.
// Found by trial and error until it felt right on the emulator.
private const val SPEED = 1f

/**
 * Scrolls a list when the phone is tilted forwards or backwards, using the accelerometer.
 *
 * Whatever angle the phone is at when this gets switched on counts as "neutral",
 * so it works the same if you're holding it upright or lying down.
 * The sensor is only registered while [enabled] is true and this screen is showing,
 * and it's released as soon as either changes, so it isn't draining battery in the background.
 *
 * Returns the current tilt in degrees so the screen can show it.
 */
@Composable
fun TiltToScroll(listState: LazyListState, enabled: Boolean): Float {
    val context = LocalContext.current
    var tilt by remember { mutableFloatStateOf(0f) }

    if (enabled) {
        DisposableEffect(Unit) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            var neutralAngle: Float? = null
            var smoothAngle = 0f

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val y = event.values[1]
                    val z = event.values[2]

                    // Front-to-back angle of the phone in degrees:
                    // 0 = standing upright, 90 = lying flat facing up.
                    // Using two axes (atan2) tells us which way it's tilting,
                    // which one axis on its own can't do.
                    val angle = Math.toDegrees(atan2(z.toDouble(), y.toDouble())).toFloat()

                    // first reading becomes the resting position
                    val base = neutralAngle ?: angle.also {
                        neutralAngle = it
                        smoothAngle = it
                    }

                    // raw readings are jumpy, so only move part of the way towards each new one
                    smoothAngle += 0.15f * (angle - smoothAngle)

                    // positive = top tipped away from you (scroll down), negative = towards you (scroll up)
                    tilt = smoothAngle - base
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    // not needed here
                }
            }

            accelerometer?.let {
                sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
                tilt = 0f
            }
        }

        // Runs once per frame and nudges the list based on the latest tilt
        LaunchedEffect(Unit) {
            while (true) {
                withFrameNanos { }
                if (abs(tilt) > DEAD_ZONE_DEGREES) {
                    listState.scrollBy((abs(tilt) - DEAD_ZONE_DEGREES) * SPEED * sign(tilt))
                }
            }
        }
    }

    return if (enabled) tilt else 0f
}