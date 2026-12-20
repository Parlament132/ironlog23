package ru.ironlog.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.time.LocalDate

/** Converts the device's lifetime counter into a per-day value. The baseline is persisted by the caller. */
class StepCounterManager(context: Context, private val onReading: (day: String, rawTotal: Long) -> Unit) : SensorEventListener {
    private val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    val isAvailable: Boolean get() = sensor != null
    fun start(): Boolean = sensor?.let { manager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) } ?: false
    fun stop() = manager.unregisterListener(this)
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER && event.values.isNotEmpty()) {
            onReading(LocalDate.now().toString(), event.values[0].toLong().coerceAtLeast(0))
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
