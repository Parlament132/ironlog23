package ru.ironlog.app.domain

import kotlin.math.roundToLong

object TrainingMath {
    fun paceSecondsPerKm(durationSeconds: Long, distanceMeters: Double): Long? =
        if (distanceMeters <= 0.0 || !distanceMeters.isFinite()) null else (durationSeconds * 1000.0 / distanceMeters).roundToLong()

    fun formatDuration(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0)
        return "%02d:%02d:%02d".format(safe / 3600, (safe % 3600) / 60, safe % 60)
    }
}
