package com.fit2081.nutritrack.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.navigation.HomeScreenActivityScreen

@Composable
fun InsightScreenContent(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))

    val patient by AuthManager.patientFlow.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(cosmosBlue),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Insights: Food Score",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.padding(8.dp))

        FoodQualityScoreProgressBar(score = patient?.vegetablesHeifaScore, text = "Vegetables", max = 10)
        FoodQualityScoreProgressBar(score = patient?.fruitHeifaScore, text = "Fruits", max = 10)
        FoodQualityScoreProgressBar(score = patient?.grainsAndCerealsHeifaScore, text = "Grains & Cereals", max = 10)
        FoodQualityScoreProgressBar(score = patient?.wholeGrainsHeifaScore, text = "Whole Grains", max = 10)
        FoodQualityScoreProgressBar(score = patient?.meatAndAlternativesHeifaScore, text = "Meat & Alternatives", max = 10)
        FoodQualityScoreProgressBar(score = patient?.dairyAndAlternativesHeifaScore, text = "Dairy", max = 10)
        FoodQualityScoreProgressBar(score = patient?.waterHeifaScore, text = "Water", max = 5)
        FoodQualityScoreProgressBar(score = patient?.unsaturatedFatHeifaScore, text = "Unsaturated Fats", max = 10)
        FoodQualityScoreProgressBar(score = patient?.sodiumHeifaScore, text = "Sodium", max = 10)
        FoodQualityScoreProgressBar(score = patient?.sugarHeifaScore, text = "Sugar", max = 10)
        FoodQualityScoreProgressBar(score = patient?.alcoholHeifaScore, text = "Alcohol", max = 5)
        FoodQualityScoreProgressBar(score = patient?.discretionaryHeifaScore, text = "Discretionary Foods", max = 10)

        Spacer(modifier = Modifier.padding(14.dp))

        Text(
            text = "Total Food Quality Score",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .padding(top = 16.dp, bottom = 8.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            textAlign = TextAlign.Left
        )

        val totalScore = patient?.heifaTotalScore?: 0.0
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            LinearProgressIndicator(
                progress = { totalScore.toFloat() / 100 },
                modifier = Modifier
                    .weight(0.7f)
                    .height(6.dp),
                color = Color.Green,
                trackColor = Color.White,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$totalScore/100",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.weight(0.3f)
            )
        }
        Button(
            onClick = {
                val shareText = "My Total Food Quality Score is $totalScore/100"
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Total Score"))
            },
            modifier = Modifier.padding(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share icon",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Total Score", color = Color.White)
            }
        }
        Button(
            onClick = {
                navController.navigate(HomeScreenActivityScreen.NutriCoach.route)
            },
            modifier = Modifier.padding(0.dp)
        ) {
            Text("Improve my diet!", color = Color.White)
        }
    }
}

@Composable
fun FoodQualityScoreProgressBar(score: Double?, text: String, max: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.width(160.dp)
        )
        LinearProgressIndicator(
            progress = { (score ?: 0.0).toFloat() / max.toFloat() },
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
            color = Color.Green,
            trackColor = Color.White,
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${score ?: 0.0}/$max",
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.width(48.dp)
        )
    }
}