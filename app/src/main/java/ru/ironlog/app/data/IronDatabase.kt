package ru.ironlog.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ActivityEntry::class, ExerciseTemplate::class, ExerciseLog::class, StepDay::class, TrainingPlan::class, Reminder::class], version = 1, exportSchema = true)
abstract class IronDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun stepDao(): StepDao
    abstract fun planDao(): PlanDao
    abstract fun reminderDao(): ReminderDao
    companion object {
        @Volatile private var INSTANCE: IronDatabase? = null
        fun get(context: Context): IronDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, IronDatabase::class.java, "iron-log.db").build().also { INSTANCE = it }
        }
    }
}
