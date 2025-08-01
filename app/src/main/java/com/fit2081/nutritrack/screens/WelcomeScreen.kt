package com.fit2081.nutritrack.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.nutritrack.navigation.MainActivityScreen
import com.fit2081.nutritrack.R

@Composable
fun WelcomeScreenContent(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(color = colorResource(R.color.CosmosBlue)),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.nutritracklogo),
            contentDescription = "Nutritrack Logo",
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .padding(25.dp)
        )
        Text(
            text = "This app provides general health and nutrition information for" +
                    " educational purposes only. It is not intended as medical advice, diagnosis" +
                    ", or treatment. Always consult a qualified healthcare professional before " +
                    "making changes to your diet, exercise, or health regimen." +
                    "\nUse this app at your own risk." +
                    "\nIf you'd like to see an Accredited Practicing Dietitian (APD)," +
                    " please visit the Monash Nutrition/Dietetics Clinic (discounted rates for " +
                    "students):" +
                    "\nhttps://www.monash.edu/medicine/scs/nutrition/clinics/nutrition",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
        Button(
            onClick = { navController.navigate(MainActivityScreen.LoginScreen.route) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .height(50.dp)
        ) {
            Text(text = "Login", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.padding(65.dp))
        Text(
            text = "Designed by Lai Chee Seng (34075151)",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}