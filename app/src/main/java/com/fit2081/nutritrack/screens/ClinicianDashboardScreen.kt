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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.UiState
import com.fit2081.nutritrack.data.genai.GenAIViewModel
import com.fit2081.nutritrack.data.patient.Patient
import com.fit2081.nutritrack.data.patient.PatientViewModel

@Composable
fun ClinicianDashboardContent(
    patientViewModel: PatientViewModel,
    modifier: Modifier = Modifier,
    genAiViewModel: GenAIViewModel = viewModel()
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))
    val patients = patientViewModel.allPatient.collectAsState(initial = emptyList()).value
    val (malePatients, femalePatients) = patients.partition { it.sex.uppercase() == "MALE" }
    val uiState by genAiViewModel.uiState.collectAsState()
    var insights by remember { mutableStateOf<List<String>>(emptyList()) }
    val averageMaleHeifa = if (malePatients.isNotEmpty()) {
        malePatients.map { it.heifaTotalScoreMale }.average()
    } else {
        0.0
    }
    val averageFemaleHeifa = if (femalePatients.isNotEmpty()) {
        femalePatients.map { it.heifaTotalScoreFemale }.average()
    } else {
        0.0
    }

    LaunchedEffect(uiState) {
        when (uiState) {
            is UiState.Loading -> {
                isLoading = true
            }
            is UiState.Success -> {
                isLoading = false
                val aiResponse = (uiState as UiState.Success).outputText
                insights = aiResponse.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            }
            is UiState.Error -> {
                isLoading = false
                insights = listOf("Error: ${(uiState as UiState.Error).errorMessage}")
            }
            else -> {
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cosmosBlue),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Clinical Dashboard",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
                .padding(16.dp),
            textAlign = TextAlign.Center
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Average HEIFA (Male) : ${"%.2f".format(averageMaleHeifa)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Average HEIFA (Female) : ${"%.2f".format(averageFemaleHeifa)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                genAiViewModel.sendPrompt(generateDataPattern(patients))
            },
            modifier = Modifier
                .wrapContentWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16),
            colors = ButtonDefaults.buttonColors(
                contentColor = Color.Black
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search icon",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Find Data Pattern", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (insights.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                items(insights.size) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = insights[index],
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(16.dp),
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

private fun generateDataPattern(patients: List<Patient>): String {
    val datasetString = StringBuilder()
    for (patient in patients) {
        val patientDataRow = listOf(
            patient.phoneNumber,
            patient.patientId,
            patient.sex,
            patient.heifaTotalScoreMale,
            patient.heifaTotalScoreFemale,
            patient.discretionaryHeifaScoreMale,
            patient.discretionaryHeifaScoreFemale,
            patient.discretionaryServeSize,
            patient.vegetablesHeifaScoreMale,
            patient.vegetablesHeifaScoreFemale,
            patient.vegetablesWithLegumesAllocatedServeSize,
            patient.legumesAllocatedVegetables,
            patient.vegetablesVariationsScore,
            patient.vegetablesCruciferous,
            patient.vegetablesTuberAndBulb,
            patient.vegetablesOther,
            patient.legumes,
            patient.vegetablesGreen,
            patient.vegetablesRedAndOrange,
            patient.fruitHeifaScoreMale,
            patient.fruitHeifaScoreFemale,
            patient.fruitServeSize,
            patient.fruitVariationsScore,
            patient.fruitPome,
            patient.fruitTropicalAndSubtropical,
            patient.fruitBerry,
            patient.fruitStone,
            patient.fruitCitrus,
            patient.fruitOther,
            patient.grainsAndCerealsHeifaScoreMale,
            patient.grainsAndCerealsHeifaScoreFemale,
            patient.grainsAndCerealsServeSize,
            patient.grainsAndCerealsNonWholeGrains,
            patient.wholeGrainsHeifaScoreMale,
            patient.wholeGrainsHeifaScoreFemale,
            patient.wholeGrainsServeSize,
            patient.meatAndAlternativesHeifaScoreMale,
            patient.meatAndAlternativesHeifaScoreFemale,
            patient.meatAndAlternativesWithLegumesAllocatedServeSize,
            patient.legumesAllocatedMeatAndAlternatives,
            patient.dairyAndAlternativesHeifaScoreMale,
            patient.dairyAndAlternativesHeifaScoreFemale,
            patient.dairyAndAlternativesServeSize,
            patient.sodiumHeifaScoreMale,
            patient.sodiumHeifaScoreFemale,
            patient.sodiumMgMilligrams,
            patient.alcoholHeifaScoreMale,
            patient.alcoholHeifaScoreFemale,
            patient.alcoholStandardDrinks,
            patient.waterHeifaScoreMale,
            patient.waterHeifaScoreFemale,
            patient.water,
            patient.waterTotalMl,
            patient.beverageTotalMl,
            patient.sugarHeifaScoreMale,
            patient.sugarHeifaScoreFemale,
            patient.sugar,
            patient.saturatedFatHeifaScoreMale,
            patient.saturatedFatHeifaScoreFemale,
            patient.saturatedFat,
            patient.unsaturatedFatHeifaScoreMale,
            patient.unsaturatedFatHeifaScoreFemale,
            patient.unsaturatedFatServeSize
        )

        datasetString.append(patientDataRow.joinToString(",")).append("\n")
    }

    return """
        Analyze the following nutritional health dataset and identify 3 interesting patterns or insights (Analysis):

        Data Heading:
        PhoneNumber,User_ID,Sex,HEIFAtotalscoreMale,HEIFAtotalscoreFemale,DiscretionaryHEIFAscoreMale,DiscretionaryHEIFAscoreFemale,Discretionaryservesize,VegetablesHEIFAscoreMale,VegetablesHEIFAscoreFemale,Vegetableswithlegumesallocatedservesize,LegumesallocatedVegetables,Vegetablesvariationsscore,VegetablesCruciferous,VegetablesTuberandbulb,VegetablesOther,Legumes,VegetablesGreen,VegetablesRedandorange,FruitHEIFAscoreMale,FruitHEIFAscoreFemale,Fruitservesize,Fruitvariationsscore,FruitPome,FruitTropicalandsubtropical,FruitBerry,FruitStone,FruitCitrus,FruitOther,GrainsandcerealsHEIFAscoreMale,GrainsandcerealsHEIFAscoreFemale,Grainsandcerealsservesize,GrainsandcerealsNonwholegrains,WholegrainsHEIFAscoreMale,WholegrainsHEIFAscoreFemale,Wholegrainsservesize,MeatandalternativesHEIFAscoreMale,MeatandalternativesHEIFAscoreFemale,Meatandalternativeswithlegumesallocatedservesize,LegumesallocatedMeatandalternatives,DairyandalternativesHEIFAscoreMale,DairyandalternativesHEIFAscoreFemale,Dairyandalternativesservesize,SodiumHEIFAscoreMale,SodiumHEIFAscoreFemale,Sodiummgmilligrams,AlcoholHEIFAscoreMale,AlcoholHEIFAscoreFemale,Alcoholstandarddrinks,WaterHEIFAscoreMale,WaterHEIFAscoreFemale,Water,WaterTotalmL,BeverageTotalmL,SugarHEIFAscoreMale,SugarHEIFAscoreFemale,Sugar,SaturatedFatHEIFAscoreMale,SaturatedFatHEIFAscoreFemale,SaturatedFat,UnsaturatedFatHEIFAscoreMale,UnsaturatedFatHEIFAscoreFemale,UnsaturatedFatservesize

        DATASET:
        $datasetString
        
        Instructions for Pattern Analysis:
        1. Make every Analysis sound fun and easy to understand
        5. Between each Analysis i want you to separate it with a '|'
        6. I want each Analysis to have around 30 words (not more then 35 words)
        7. I don't want any headings or anything, just display the insights separated by '|'
    """.trimIndent()
}