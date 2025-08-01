package com.fit2081.nutritrack.data.foodintake

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_intake")
data class FoodIntake (
    @PrimaryKey
    val patientId: String,
    val eatsFruits: Boolean,
    val eatsVegetables: Boolean,
    val eatsGrains: Boolean,
    val eatsRedMeat: Boolean,
    val eatsSeafood: Boolean,
    val eatsPoultry: Boolean,
    val eatsFish: Boolean,
    val eatsEggs: Boolean,
    val eatsNutsSeeds: Boolean,
    val personaType: String,
    val mealTime: String,
    val sleepTime: String,
    val wakeTime: String
)