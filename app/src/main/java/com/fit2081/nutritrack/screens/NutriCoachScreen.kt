package com.fit2081.nutritrack.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.UiState
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.fruityvice.FruityViceViewModel
import com.fit2081.nutritrack.data.genai.GenAIViewModel
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTips
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTipsViewModel
import com.fit2081.nutritrack.navigation.HomeScreenActivityScreen
import kotlinx.coroutines.launch

@Composable
fun NutriCoachScreenContent(
    selectedID: String,
    modifier: Modifier = Modifier,
    nutriCoachTipsViewModel: NutriCoachTipsViewModel,
    foodIntakeViewModel: FoodIntakeViewModel,
    navController: NavHostController,
    genAiViewModel: GenAIViewModel = viewModel(),
    fruityViceViewModel: FruityViceViewModel = viewModel()
) {
    val context = LocalContext.current
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))

    val patient = AuthManager.patient
    var message by remember { mutableStateOf("Click the button for your motivational boost!") }
    var showTipsDialog by remember { mutableStateOf(false) }
    val uiState by genAiViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedID) {
        nutriCoachTipsViewModel.loadTipsForPatient(selectedID)
    }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            val newTip = (uiState as UiState.Success).outputText
            message = newTip

            if (newTip != "Click the button for your motivational boost!" && !newTip.startsWith("Error:")) {
                coroutineScope.launch {
                    nutriCoachTipsViewModel.insertTip(
                        NutriCoachTips(
                            patientId = selectedID,
                            tips = newTip
                        )
                    )
                }
            }
        } else if (uiState is UiState.Error) {
            message = (uiState as UiState.Error).errorMessage
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(cosmosBlue),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NutriCoach",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        if ((patient?.fruitServeSize ?: 0.0) < 2 || hasSufficientFruitVariety(patient)) {
            FruitDetailRetrieval(fruityViceViewModel)
        } else {
            AsyncImage(
                model = "https://picsum.photos/200",
                contentDescription = "Random NutriCoach Image",
                modifier = Modifier
                    .size(400.dp)
                    .padding(8.dp)
            )
        }

        HorizontalDivider(
            color = Color.White,
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(
                onClick = {
                    navController.navigate(HomeScreenActivityScreen.Schedule.route)
                },
                modifier = Modifier.wrapContentWidth()
            ) {
                Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Generate Schedule",
                        tint = Color.White
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Generate Schedule",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Arrow Right",
                    tint = Color.White
                )
            }
        }
    }
        HorizontalDivider(
            color = Color.White,
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            val prompt = generatePersonalizedPrompt(patient, foodIntakeViewModel)
                            genAiViewModel.sendPrompt(prompt)
                        } catch (e: Exception) {
                            message = "Error generating tip. Please try again."
                        }
                    }
                },
                modifier = Modifier.wrapContentWidth(),
                shape = RoundedCornerShape(16)
            ) {
                Text("Generate Tip")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(color = Color.White)
                }
                else -> {
                    Text(
                        text = message,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { showTipsDialog = true },
                modifier = Modifier
                    .wrapContentWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(16)
            ) {
                Text("View Saved Tips")
            }
        }

        if (showTipsDialog) {
            SavedTipsDialog(
                nutriCoachTipsViewModel = nutriCoachTipsViewModel,
                onDismiss = { showTipsDialog = false }
            )
        }
    }
}

private fun hasSufficientFruitVariety(patient: AuthManager.PatientInfo?): Boolean {
    if (patient == null) return false

    val fruitTypes = listOf(
        patient.fruitPome,
        patient.fruitTropicalAndSubtropical,
        patient.fruitBerry,
        patient.fruitStone,
        patient.fruitCitrus,
        patient.fruitOther
    )

    val nonZeroTypes = fruitTypes.count { it > 0.0 }

    return nonZeroTypes < 2
}

private suspend fun generatePersonalizedPrompt(
    patient: AuthManager.PatientInfo?,
    foodIntakeViewModel: FoodIntakeViewModel
): String {
    if (patient == null) {
        return "Generate a general motivational message about healthy eating."
    }

    val foodIntake = try {
        patient.patientId.let { patientId ->
            foodIntakeViewModel.getFoodIntakeById(patientId)
        }
    } catch (e: Exception) {
        null
    } ?: return "Generate a motivational message about balanced nutrition and the importance of tracking food habits."

    val nutritionDataBuilder = StringBuilder()

    nutritionDataBuilder.append("Patient Sex: ${patient.sex}\n")

    nutritionDataBuilder.append("Overall HEIFA Score: ${patient.heifaTotalScore}/100\n")

    nutritionDataBuilder.append("\nFood Group Scores (Higher is better):\n")
    nutritionDataBuilder.append("- Vegetables Score: ${patient.vegetablesHeifaScore}/10, Servings: ${patient.vegetablesWithLegumesAllocatedServeSize}\n")
    nutritionDataBuilder.append("- Fruit Score: ${patient.fruitHeifaScore}/10, Servings: ${patient.fruitServeSize}\n")
    nutritionDataBuilder.append("- Grains/Cereals Score: ${patient.grainsAndCerealsHeifaScore}/10, Servings: ${patient.grainsAndCerealsServeSize}\n")
    nutritionDataBuilder.append("- Whole Grains Score: ${patient.wholeGrainsHeifaScore}/10, Servings: ${patient.wholeGrainsServeSize}\n")
    nutritionDataBuilder.append("- Meat & Alternatives Score: ${patient.meatAndAlternativesHeifaScore}/10, Servings: ${patient.meatAndAlternativesWithLegumesAllocatedServeSize}\n")
    nutritionDataBuilder.append("- Dairy & Alternatives Score: ${patient.dairyAndAlternativesHeifaScore}/10, Servings: ${patient.dairyAndAlternativesServeSize}\n")
    nutritionDataBuilder.append("- Water Score: ${patient.waterHeifaScore}/5, Amount: ${patient.waterTotalMl}ml\n")
    nutritionDataBuilder.append("- Healthy Fats Score: ${patient.unsaturatedFatHeifaScore}/10, Servings: ${patient.unsaturatedFatServeSize}\n")

    nutritionDataBuilder.append("\nAreas For Improvement (Lower is worse):\n")
    nutritionDataBuilder.append("- Discretionary Foods Score: ${patient.discretionaryHeifaScore}/10\n")
    nutritionDataBuilder.append("- Sodium Score: ${patient.sodiumHeifaScore}/10 (${patient.sodiumMgMilligrams}mg)\n")
    nutritionDataBuilder.append("- Sugar Score: ${patient.sugarHeifaScore}/10\n")
    nutritionDataBuilder.append("- Saturated Fat Score: ${patient.saturatedFatHeifaScore}/10\n")
    nutritionDataBuilder.append("- Alcohol Score: ${patient.alcoholHeifaScore}/5 (${patient.alcoholStandardDrinks} drinks)\n")

    nutritionDataBuilder.append("\nDietary Diversity:\n")
    nutritionDataBuilder.append("- Vegetable Variety Score: ${patient.vegetablesVariationsScore}/10\n")
    nutritionDataBuilder.append("- Fruit Variety Score: ${patient.fruitVariationsScore}/10\n")

    nutritionDataBuilder.append("\nCurrent Food Intake Behavior:\n")
    nutritionDataBuilder.append("- Eats Fruits: ${foodIntake.eatsFruits}\n")
    nutritionDataBuilder.append("- Eats Vegetables: ${foodIntake.eatsVegetables}\n")
    nutritionDataBuilder.append("- Eats Grains: ${foodIntake.eatsGrains}\n")
    nutritionDataBuilder.append("- Eats Red Meat: ${foodIntake.eatsRedMeat}\n")
    nutritionDataBuilder.append("- Eats Seafood: ${foodIntake.eatsSeafood}\n")
    nutritionDataBuilder.append("- Eats Poultry: ${foodIntake.eatsPoultry}\n")
    nutritionDataBuilder.append("- Eats Fish: ${foodIntake.eatsFish}\n")
    nutritionDataBuilder.append("- Eats Eggs: ${foodIntake.eatsEggs}\n")
    nutritionDataBuilder.append("- Eats Nuts/Seeds: ${foodIntake.eatsNutsSeeds}\n")

    nutritionDataBuilder.append("\nLifestyle Information:\n")
    nutritionDataBuilder.append("- Persona Type: ${foodIntake.personaType}\n")
    nutritionDataBuilder.append("- Typical Meal Time: ${foodIntake.mealTime}\n")
    nutritionDataBuilder.append("- Sleep Time: ${foodIntake.sleepTime}\n")
    nutritionDataBuilder.append("- Wake Time: ${foodIntake.wakeTime}\n")

    return """
        Using the detailed nutrition profile below, generate a personalized, motivational, and encouraging message (max 35 words) for the patient. 
        The tone should be positive, supportive, and empowering rather than critical. 
        Avoid being too technical, but include one practical tip they can implement.
        Tailor the message to match that personality type.
        
        PATIENT NUTRITION PROFILE:
        $nutritionDataBuilder
    """.trimIndent()
}

@Composable
fun SavedTipsDialog(
    nutriCoachTipsViewModel: NutriCoachTipsViewModel,
    onDismiss: () -> Unit
) {
    val tips by nutriCoachTipsViewModel.patientTips.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Motivational Tips",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close dialog"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (tips.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No saved tips yet.\nGenerate some motivational tips first!",
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(tips.size) { index ->
                            val tip = tips[index]
                            TipCard(
                                tip = tip,
                                onDelete = {
                                    coroutineScope.launch {
                                        nutriCoachTipsViewModel.deleteTip(tip)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TipCard(
    tip: NutriCoachTips,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = tip.tips,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete tip",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun FruitDetailRetrieval(
    viewModel: FruityViceViewModel = viewModel()
) {
    var fruitName by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val fruitData by viewModel.fruitData.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        OutlinedTextField(
            value = fruitName,
            onValueChange = { fruitName = it },
            label = { Text("Enter fruit name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLabelColor = Color.White,
                unfocusedLabelColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = true,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (fruitName.isNotBlank()) {
                            viewModel.fetchFruitData(fruitName)
                        }
                    }
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .padding(8.dp)
        ) {
            when (uiState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White
                    )
                }
                is UiState.Error -> {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        colors = CardDefaults.cardColors(
                            containerColor = colorResource(R.color.CardBlue)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = (uiState as UiState.Error).errorMessage,
                                    fontSize = 18.sp,
                                    color = Color.Red
                                )
                            }
                        }
                    }
                }
                is UiState.Success, is UiState.Initial -> {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        colors = CardDefaults.cardColors(
                            containerColor = colorResource(R.color.CardBlue)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Fruit Information",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            HorizontalDivider(
                                color = Color.White,
                                thickness = 1.dp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            if (fruitData != null) {
                                Column {
                                    FruitInfoRow("Name", fruitData?.name ?: "")
                                    FruitInfoRow("Family", fruitData?.family ?: "")
                                    FruitInfoRow("Genus", fruitData?.genus ?: "")
                                    FruitInfoRow("Order", fruitData?.order ?: "")

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Nutritional Information",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White,
                                    )
                                    HorizontalDivider(
                                        color = Color.White,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )

                                    FruitInfoRow("Calories", "${fruitData?.calories}")
                                    FruitInfoRow("Carbohydrates", "${fruitData?.carbohydrates}g")
                                    FruitInfoRow("Fat", "${fruitData?.fat}g")
                                    FruitInfoRow("Protein", "${fruitData?.protein}g")
                                    FruitInfoRow("Sugar", "${fruitData?.sugar}g")
                                }
                            } else {
                                Text(
                                    text = "Enter a fruit name and search to see nutritional information",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FruitInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp
        )
    }
}