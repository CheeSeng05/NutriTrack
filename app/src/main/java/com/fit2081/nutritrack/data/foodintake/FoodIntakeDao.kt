package com.fit2081.nutritrack.data.foodintake

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FoodIntakeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFoodIntake(foodIntake: FoodIntake)

    @Query("SELECT * FROM food_intake WHERE patientId = :patientId")
    suspend fun getFoodIntakeById(patientId: String): FoodIntake?

    @Query("DELETE FROM food_intake WHERE patientId = :patientId")
    suspend fun deleteFoodIntake(patientId: String)

}