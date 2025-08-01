package com.fit2081.nutritrack.data.fruityvice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fit2081.nutritrack.data.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.IOException
import org.json.JSONObject

class FruityViceViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<UiState> =
        MutableStateFlow(UiState.Initial)
    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    private val _fruitData = MutableStateFlow<FruitData?>(null)
    val fruitData: StateFlow<FruitData?> = _fruitData.asStateFlow()

    fun fetchFruitData(fruitName: String) {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val client = OkHttpClient()
                    val request = Request.Builder()
                        .url("https://www.fruityvice.com/api/fruit/$fruitName")
                        .build()

                    val response = client.newCall(request).execute()
                    if (!response.isSuccessful) throw IOException("Unexpected code $response")

                    val jsonString = response.body?.string() ?: throw IOException("Empty response body")
                    val jsonObject = JSONObject(jsonString)

                    val name = jsonObject.getString("name")
                    val id = jsonObject.getInt("id")
                    val family = jsonObject.getString("family")
                    val order = jsonObject.getString("order")
                    val genus = jsonObject.getString("genus")

                    val nutritions = jsonObject.getJSONObject("nutritions")
                    val calories = nutritions.getDouble("calories")
                    val fat = nutritions.getDouble("fat")
                    val sugar = nutritions.getDouble("sugar")
                    val carbohydrates = nutritions.getDouble("carbohydrates")
                    val protein = nutritions.getDouble("protein")

                    FruitData(
                        name = name,
                        id = id,
                        family = family,
                        order = order,
                        genus = genus,
                        calories = calories,
                        fat = fat,
                        sugar = sugar,
                        carbohydrates = carbohydrates,
                        protein = protein
                    )
                }

                _fruitData.value = result
                _uiState.value = UiState.Success("Fruit data loaded successfully")
            } catch (e: Exception) {
                _fruitData.value = null
                _uiState.value = UiState.Error("Error: Please Enter a valid Fruit Name")
            }
        }
    }
}

data class FruitData(
    val name: String,
    val id: Int,
    val family: String,
    val order: String,
    val genus: String,
    val calories: Double,
    val fat: Double,
    val sugar: Double,
    val carbohydrates: Double,
    val protein: Double
)