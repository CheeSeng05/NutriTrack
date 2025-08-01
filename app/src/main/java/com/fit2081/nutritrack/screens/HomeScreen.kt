package com.fit2081.nutritrack.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.fit2081.nutritrack.QuestionnaireActivity
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.navigation.HomeScreenActivityScreen

@Composable
fun HomeScreenContent(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))
    val patient = AuthManager.patient
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(cosmosBlue)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Hello,",
            fontSize = 16.sp,
            color = Color(ContextCompat.getColor(context, R.color.white)),
            modifier = Modifier.padding(start = 8.dp).padding(top = 8.dp)
        )
        Text(
            text = "${patient?.name}",
            fontSize = 28.sp,
            color = Color(ContextCompat.getColor(context, R.color.white)),
            modifier = Modifier.padding(start = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "You've already filled in your Food Intake Questionnaire, but you can change details here:",
                fontSize = 11.sp,
                color = Color(ContextCompat.getColor(context, R.color.white)),
                modifier = Modifier
                    .padding(start = 8.dp, top = 8.dp)
                    .weight(0.7f)
            )
            Button(
                onClick = {
                    val intent = Intent(context, QuestionnaireActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .weight(0.3f)
                    .padding(end = 8.dp, top = 8.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Edit",
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.padding(6.dp))
        Image(
            painter = painterResource(id = R.drawable.home_screen_image),
            contentDescription = "Sample Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Score",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(ContextCompat.getColor(context, R.color.white)),
                modifier = Modifier.padding(start = 8.dp)
            )
            TextButton(
                onClick = {
                    navController.navigate(HomeScreenActivityScreen.Insights.route)
                },
                modifier = Modifier,
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "See all scores",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "See all scores",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Text(
            text = "Your Food Quality Score: ${patient?.heifaTotalScore ?: 0}/100",
            fontSize = 22.sp,
            color = Color.White,
            modifier = Modifier.padding(8.dp)
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(top = 38.dp)
                .padding(horizontal = 8.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Text(
            text = "What is the food Quality Score?",
            fontSize = 17.sp,
            color = Color(ContextCompat.getColor(context, R.color.white)),
            modifier = Modifier
                .padding(start = 8.dp, top = 8.dp),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your Food Quality Score provides a snapshot of how well your eating patterns " +
                    "align with established food guidelines, helping you identify both strengths " +
                    "and opportunities for improvement in your diet.",
            fontSize = 12.sp,
            color = Color(ContextCompat.getColor(context, R.color.white)),
            modifier = Modifier
                .padding(start = 8.dp, top = 8.dp)
        )
        Spacer(modifier = Modifier.padding(6.dp))
        Text(
            text = "This personalized measurement considers various food groups including " +
                    "vegetables, fruits, whole grains, and proteins to give you practical insights" +
                    " for making healthier food choices.",
            fontSize = 12.sp,
            color = Color(ContextCompat.getColor(context, R.color.white)),
            modifier = Modifier
                .padding(start = 8.dp, top = 8.dp)
        )
    }
}