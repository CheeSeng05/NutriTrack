package com.fit2081.nutritrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fit2081.nutritrack.data.foodintake.FoodIntake
import com.fit2081.nutritrack.data.foodintake.FoodIntakeDao
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTips
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTipsDao
import com.fit2081.nutritrack.data.patient.Patient
import com.fit2081.nutritrack.data.patient.PatientDao

@Database(entities = [Patient::class, FoodIntake::class, NutriCoachTips::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao

    abstract fun foodIntakeDao(): FoodIntakeDao

    abstract fun nutriCoachTipsDao(): NutriCoachTipsDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "nutritrack_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}