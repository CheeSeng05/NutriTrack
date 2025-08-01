package com.fit2081.nutritrack.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.UiState
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.genai.GenAIViewModel
import com.fit2081.nutritrack.navigation.HomeScreenActivityScreen
import kotlinx.coroutines.launch

@Composable
fun ScheduleScreenContent(
    foodIntakeViewModel: FoodIntakeViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    genAiViewModel: GenAIViewModel = viewModel()
) {
    ScheduleScreen(
        foodIntakeViewModel = foodIntakeViewModel,
        navController = navController,
        genAiViewModel = genAiViewModel,
        modifier = modifier
    )
}

@Composable
fun ScheduleScreen(
    foodIntakeViewModel: FoodIntakeViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    genAiViewModel: GenAIViewModel = viewModel()
) {
    val context = LocalContext.current
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))
    val cardBlue = colorResource(R.color.CardBlue)

    val patient = AuthManager.patient
    var scheduleText by remember { mutableStateOf("Click the button below to generate your personalized daily routine schedule!") }
    val uiState by genAiViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            scheduleText = (uiState as UiState.Success).outputText
        } else if (uiState is UiState.Error) {
            scheduleText = "Error generating schedule: ${(uiState as UiState.Error).errorMessage}\n\nPlease try again."
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    cosmosBlue
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = {
                        navController.navigate(HomeScreenActivityScreen.NutriCoach.route) {
                            popUpTo(HomeScreenActivityScreen.HomeScreen.route) {
                                saveState = false
                            }
                            launchSingleTop = true
                            restoreState = false
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to NutriCoach",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Schedule",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = null,
                        tint = cosmosBlue,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Personalized Daily Routine",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = cosmosBlue,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Get a customized schedule tailored to your health goals and lifestyle",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val prompt = generateSchedulePrompt(patient, foodIntakeViewModel)
                                genAiViewModel.sendPrompt(prompt)
                            } catch (e: Exception) {
                                scheduleText = "Error generating schedule. Please try again."
                            }
                        }
                    },
                    modifier = Modifier.wrapContentWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Generate My Daily Schedule",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(6.dp, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = cardBlue
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (uiState) {
                        is UiState.Loading -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(32.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(bottom = 20.dp)
                                )
                                Text(
                                    text = "Generating your personalized schedule...",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "This may take a few moments",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {
                            Column {
                                if (uiState !is UiState.Initial) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DateRange,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .padding(end = 8.dp)
                                        )
                                        Text(
                                            text = "Your Personalized Schedule",
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.3f),
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                }

                                Text(
                                    text = scheduleText,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    textAlign = if (uiState is UiState.Initial) TextAlign.Center else TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBlue.copy(alpha = 0.8f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "About Your Schedule",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "This schedule is personalized based on your:",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    val infoPoints = listOf(
                        "• Current nutrition profile and HEIFA scores",
                        "• Food preferences and dietary habits",
                        "• Sleep and wake times",
                        "• Lifestyle and persona type",
                        "• Areas for improvement identified in your assessment"
                    )

                    infoPoints.forEach { point ->
                        Text(
                            text = point,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private suspend fun generateSchedulePrompt(
    patient: AuthManager.PatientInfo?,
    foodIntakeViewModel: FoodIntakeViewModel
): String {
    if (patient == null) {
        return "Generate a general healthy daily routine schedule focusing on balanced nutrition, regular meal times, physical activity, and adequate sleep."
    }

    val foodIntake = try {
        patient.patientId.let { patientId ->
            foodIntakeViewModel.getFoodIntakeById(patientId)
        }
    } catch (e: Exception) {
        null
    } ?: return "Generate a comprehensive daily routine schedule that includes balanced meal planning, regular physical activity, adequate hydration, and proper sleep hygiene."

    val profileBuilder = StringBuilder()

    profileBuilder.append("PATIENT PROFILE:\n")
    profileBuilder.append("Sex: ${patient.sex}\n")
    profileBuilder.append("Overall HEIFA Score: ${patient.heifaTotalScore}/100\n\n")

    profileBuilder.append("NUTRITION SCORES:\n")
    profileBuilder.append("- Vegetables: ${patient.vegetablesHeifaScore}/10 (${patient.vegetablesWithLegumesAllocatedServeSize} servings)\n")
    profileBuilder.append("- Fruit: ${patient.fruitHeifaScore}/10 (${patient.fruitServeSize} servings)\n")
    profileBuilder.append("- Grains/Cereals: ${patient.grainsAndCerealsHeifaScore}/10 (${patient.grainsAndCerealsServeSize} servings)\n")
    profileBuilder.append("- Whole Grains: ${patient.wholeGrainsHeifaScore}/10 (${patient.wholeGrainsServeSize} servings)\n")
    profileBuilder.append("- Meat & Alternatives: ${patient.meatAndAlternativesHeifaScore}/10 (${patient.meatAndAlternativesWithLegumesAllocatedServeSize} servings)\n")
    profileBuilder.append("- Dairy & Alternatives: ${patient.dairyAndAlternativesHeifaScore}/10 (${patient.dairyAndAlternativesServeSize} servings)\n")
    profileBuilder.append("- Water: ${patient.waterHeifaScore}/5 (${patient.waterTotalMl}ml)\n")
    profileBuilder.append("- Healthy Fats: ${patient.unsaturatedFatHeifaScore}/10 (${patient.unsaturatedFatServeSize} servings)\n\n")

    profileBuilder.append("AREAS FOR IMPROVEMENT:\n")
    profileBuilder.append("- Discretionary Foods: ${patient.discretionaryHeifaScore}/10\n")
    profileBuilder.append("- Sodium: ${patient.sodiumHeifaScore}/10 (${patient.sodiumMgMilligrams}mg)\n")
    profileBuilder.append("- Sugar: ${patient.sugarHeifaScore}/10\n")
    profileBuilder.append("- Saturated Fat: ${patient.saturatedFatHeifaScore}/10\n")
    profileBuilder.append("- Alcohol: ${patient.alcoholHeifaScore}/5 (${patient.alcoholStandardDrinks} drinks)\n\n")

    profileBuilder.append("DIETARY VARIETY:\n")
    profileBuilder.append("- Vegetable Variety: ${patient.vegetablesVariationsScore}/10\n")
    profileBuilder.append("- Fruit Variety: ${patient.fruitVariationsScore}/10\n\n")

    profileBuilder.append("FOOD PREFERENCES:\n")
    profileBuilder.append("- Fruits: ${foodIntake.eatsFruits}\n")
    profileBuilder.append("- Vegetables: ${foodIntake.eatsVegetables}\n")
    profileBuilder.append("- Grains: ${foodIntake.eatsGrains}\n")
    profileBuilder.append("- Red Meat: ${foodIntake.eatsRedMeat}\n")
    profileBuilder.append("- Seafood: ${foodIntake.eatsSeafood}\n")
    profileBuilder.append("- Poultry: ${foodIntake.eatsPoultry}\n")
    profileBuilder.append("- Fish: ${foodIntake.eatsFish}\n")
    profileBuilder.append("- Eggs: ${foodIntake.eatsEggs}\n")
    profileBuilder.append("- Nuts/Seeds: ${foodIntake.eatsNutsSeeds}\n\n")

    profileBuilder.append("LIFESTYLE INFORMATION:\n")
    profileBuilder.append("- Persona Type: ${foodIntake.personaType}\n")
    profileBuilder.append("- Typical Meal Time: ${foodIntake.mealTime}\n")
    profileBuilder.append("- Sleep Time: ${foodIntake.sleepTime}\n")
    profileBuilder.append("- Wake Time: ${foodIntake.wakeTime}\n")

    return """
        Create a comprehensive, personalized daily routine schedule for this patient. The schedule should be structured by time of day and include:

        1. Wake-up routine** (based on their wake time: ${foodIntake.wakeTime})
        2. Breakfast suggestions** (addressing their nutritional gaps)
        3. Morning activities** (including hydration reminders)
        4. Lunch recommendations** (incorporating their food preferences)
        5. Afternoon habits** (snacks, activities)
        6. Dinner planning** (focusing on areas needing improvement)
        7. Evening routine** (leading to their sleep time: ${foodIntake.sleepTime})
        8. Meal prep suggestions** (based on their meal timing preference: ${foodIntake.mealTime})

        Key Focus Areas Based on Profile:
        - Address low-scoring nutritional areas
        - Incorporate foods they enjoy
        - Provide specific meal timing recommendations
        - Suggest physical activity appropriate for their persona type
        - Consider their sleep schedule for optimal meal timing

        Format Requirements:
        - Use clear time blocks (e.g. "6:30 AM - 7:00 AM")
        - Provide specific, actionable recommendations
        - Include brief explanations for key suggestions
        - Make it practical and realistic for daily implementation
        - Don't use any Bolded fonts or any special font types
        - Adapt to their persona type: ${foodIntake.personaType}

        **Patient Nutrition Profile:**
        $profileBuilder
    """.trimIndent()
}