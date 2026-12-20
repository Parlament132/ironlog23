package ru.ironlog.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val durationSeconds: Long,
    val kind: String,
    val distanceMeters: Double = 0.0,
    val note: String = ""
)

@Entity(tableName = "exercise_templates")
data class ExerciseTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10
)

@Entity(tableName = "exercise_logs")
data class ExerciseLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val loggedAt: Long,
    val note: String = ""
)

@Entity(tableName = "step_days")
data class StepDay(
    @PrimaryKey val day: String,
    val steps: Long,
    val sensorBaseline: Long,
    val updatedAt: Long
)

@Entity(tableName = "training_plans")
data class TrainingPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val weekdaysCsv: String,
    val exerciseItemsJson: String = "[]",
    val enabled: Boolean = true
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val message: String,
    val hour: Int,
    val minute: Int,
    val weekdaysCsv: String,
    val enabled: Boolean = true
)
