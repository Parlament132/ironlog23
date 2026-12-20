package ru.ironlog.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY startedAt DESC") fun observeAll(): Flow<List<ActivityEntry>>
    @Insert suspend fun insert(item: ActivityEntry): Long
    @Delete suspend fun delete(item: ActivityEntry)
    @Query("SELECT * FROM activities WHERE id=:id") suspend fun get(id: Long): ActivityEntry?
}
@Dao interface ExerciseDao {
    @Query("SELECT * FROM exercise_templates ORDER BY name") fun observeTemplates(): Flow<List<ExerciseTemplate>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveTemplate(item: ExerciseTemplate): Long
    @Delete suspend fun deleteTemplate(item: ExerciseTemplate)
    @Query("SELECT * FROM exercise_logs ORDER BY loggedAt DESC") fun observeLogs(): Flow<List<ExerciseLog>>
    @Insert suspend fun addLog(item: ExerciseLog): Long
    @Delete suspend fun deleteLog(item: ExerciseLog)
}
@Dao interface StepDao {
    @Query("SELECT * FROM step_days ORDER BY day DESC") fun observeDays(): Flow<List<StepDay>>
    @Query("SELECT * FROM step_days WHERE day=:day") suspend fun get(day: String): StepDay?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(day: StepDay)
}
@Dao interface PlanDao {
    @Query("SELECT * FROM training_plans ORDER BY title") fun observeAll(): Flow<List<TrainingPlan>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(item: TrainingPlan): Long
    @Delete suspend fun delete(item: TrainingPlan)
}
@Dao interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour, minute") fun observeAll(): Flow<List<Reminder>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(item: Reminder): Long
    @Delete suspend fun delete(item: Reminder)
}
