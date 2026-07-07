package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AttendanceSession
import com.example.data.model.Teacher

@Database(
    entities = [Teacher::class, AttendanceSession::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun teacherDao(): TeacherDao
    abstract fun attendanceSessionDao(): AttendanceSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "attendflo_database"
                )
                .fallbackToDestructiveMigration() // safe during prototyping
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
