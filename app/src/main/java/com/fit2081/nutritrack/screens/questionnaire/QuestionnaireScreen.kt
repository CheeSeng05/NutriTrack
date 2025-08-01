package com.fit2081.nutritrack.screens.questionnaire

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.fit2081.nutritrack.HomeActivity
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.WelcomeActivity
import com.fit2081.nutritrack.data.foodintake.FoodIntake
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.patient.Patient
import com.fit2081.nutritrack.data.patient.PatientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    patientViewModel: PatientViewModel,
    selectedID: String
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val context = LocalContext.current
    var currentPatient by remember { mutableStateOf<Patient?>(null) }

    LaunchedEffect(selectedID) {
        currentPatient = patientViewModel.getPatientById(selectedID)
    }

    val completedQuestionnaire = currentPatient?.completedQuestionnaire ?: false

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = {
            Text(
                "Food Intake Questionnaire",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                if (completedQuestionnaire) {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                } else {
                    val intent = Intent(context, WelcomeActivity::class.java)
                    context.startActivity(intent)
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        scrollBehavior = scrollBehavior
    )
}

data class PersonaInfo(
    val name: String,
    val description: String,
    val imageResId: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaDropdown(
    selectedPersona: String,
    onPersonaChange: (String) -> Unit
) {
    val context = LocalContext.current
    val personaOptions = listOf(
        "Health Devotee",
        "Mindful Eater",
        "Wellness Striver",
        "Balance Seeker",
        "Health Procrastinator",
        "Food Carefree"
    )
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp, vertical = 3.dp)
            .wrapContentHeight()
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = selectedPersona,
                onValueChange = {},
                readOnly = true,
                shape = CircleShape,
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(
                    cursorColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 0.dp, bottom = 0.dp)
                    .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true),
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                personaOptions.forEach { persona ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = persona,
                                color = Color.Black,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth()
                                    .padding(top = 0.dp, bottom = 0.dp)
                                    .wrapContentHeight()
                            )
                        },
                        onClick = {
                            onPersonaChange(persona)
                            expanded = false
                            Toast.makeText(context, "$persona selected", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TimePickerButton(
    label: String,
    selectedTime: String,
    onTimeSelected: (String) -> Unit
) {
    val mContext = LocalContext.current
    val mCalendar = remember { Calendar.getInstance() }
    val mHour = mCalendar.get(Calendar.HOUR_OF_DAY)
    val mMinute = mCalendar.get(Calendar.MINUTE)

    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.weight(0.6f)
        )

        Box(
            modifier = Modifier
                .weight(0.4f)
                .clickable { showDialog = true }
                .border(
                    width = 3.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .heightIn(min = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = selectedTime.ifEmpty { "Select Time" },
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Time picker",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showDialog) {
        val dialog = TimePickerDialog(
            mContext,
            { _, hour: Int, minute: Int ->
                onTimeSelected("%02d:%02d".format(hour, minute))
                showDialog = false
            },
            mHour,
            mMinute,
            false
        )
        dialog.setOnCancelListener {
            showDialog = false
        }

        dialog.setOnDismissListener {
            showDialog = false
        }
        dialog.show()
    }
}

@Composable
fun SaveButton(
    foodStates: Map<String, Boolean>,
    selectedPersona: String,
    timeStates: Map<String, String>,
    selectedID: String,
    foodIntakeViewModel: FoodIntakeViewModel?,
    context: Context,
    patientViewModel: PatientViewModel?
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
                val atLeastOneSelected = foodStates.any { it.value } && selectedPersona.isNotEmpty()
                        && timeStates.all { it.value.isNotEmpty() }

                if (!atLeastOneSelected){
                    Toast.makeText(context, "Please fill in the Questionnaire", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val uniqueTimes = timeStates.values.toSet()
                if (uniqueTimes.size != 3 && timeStates.values.first().isNotEmpty()) {
                    Toast.makeText(context, "All three times cannot be the same. Please select different times.", Toast.LENGTH_LONG).show()
                    return@Button
                }
                val foodIntake = FoodIntake(
                    patientId = selectedID,
                    eatsFruits = foodStates["Fruits"] ?: false,
                    eatsVegetables = foodStates["Vegetables"] ?: false,
                    eatsGrains = foodStates["Grains"] ?: false,
                    eatsRedMeat = foodStates["Red_Meat"] ?: false,
                    eatsSeafood = foodStates["Seafood"] ?: false,
                    eatsPoultry = foodStates["Poultry"] ?: false,
                    eatsFish = foodStates["Fish"] ?: false,
                    eatsEggs = foodStates["Eggs"] ?: false,
                    eatsNutsSeeds = foodStates["Nuts/Seeds"] ?: false,
                    personaType = selectedPersona,
                    mealTime = timeStates["time_eat"] ?: "",
                    sleepTime = timeStates["time_sleep"] ?: "",
                    wakeTime = timeStates["time_wake"] ?: ""
                )

                foodIntakeViewModel?.upsertFoodIntake(foodIntake)

                patientViewModel?.updateCompletedQuestionnaire(selectedID, true)

                Toast.makeText(context, "Preferences saved!", Toast.LENGTH_SHORT).show()
                val intent = Intent(context, HomeActivity::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier
                .wrapContentSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Save")
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.Done,
                    contentDescription = "Save icon",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun QuestionnaireScreen(
    selectedID: String,
    viewModel: QuestionnaireViewModel,
    foodIntakeViewModel: FoodIntakeViewModel? = null,
    patientViewModel: PatientViewModel? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val cosmosBlue = Color(ContextCompat.getColor(context, R.color.CosmosBlue))
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cosmosBlue)
    ) {
        TopAppBar(patientViewModel!!, selectedID)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Tick all the food categories you can eat",
                fontSize = 16.sp,
                color = Color(ContextCompat.getColor(context, R.color.white)),
                modifier = Modifier.padding(start = 16.dp, top = 16.dp)
            )

            FoodCategoriesColumn(
                foodStates = uiState.foodStates,
                onCheckedChange = { category, checked ->
                    viewModel.updateFoodCategory(category, checked)
                }
            )

            Text(
                "Your Persona",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp)
            )

            Text(
                "People can be broadly classified into 6 different types based on " +
                        "their eating preferences. Click on each button below to find out " +
                        "the different types and select the type that fits you!",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )

            PersonaButtonsColumn()

            PersonaDropdown(
                selectedPersona = uiState.selectedPersona,
                onPersonaChange = { viewModel.updateSelectedPersona(it) }
            )

            listOf(
                "What time of day approx. do you normally eat your biggest meal?" to "time_eat",
                "What time of day approx. do you go to sleep at night?" to "time_sleep",
                "What time of day approx. do you wake up in the morning?" to "time_wake"
            ).forEach { (label, key) ->
                TimePickerButton(
                    label = label,
                    selectedTime = uiState.timeStates[key] ?: "",
                    onTimeSelected = { time ->
                        viewModel.updateTime(key, time)
                    }
                )
            }

            SaveButton(
                foodStates = uiState.foodStates,
                selectedPersona = uiState.selectedPersona,
                timeStates = uiState.timeStates,
                selectedID = selectedID,
                foodIntakeViewModel = foodIntakeViewModel,
                context = context,
                patientViewModel = patientViewModel
            )
        }
    }
}

@Composable
fun FoodCategoriesColumn(
    foodStates: Map<String, Boolean>,
    onCheckedChange: (String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        foodStates.entries.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (category, checked) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onCheckedChange(category, it) }
                        )
                        Text(
                            category.replace("_", " "),
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PersonaButtonsColumn() {
    val personasList = listOf(
        PersonaInfo(
            "Health Devotee",
            "I'm passionate about healthy eating & health plays a big part in " +
                    "my life. I use social media to follow active lifestyle " +
                    "personalities or get new recipes/exercise ideas. I may even buy " +
                    "superfoods or follow a particular type of diet. I like to think " +
                    "I am super healthy.",
            R.drawable.persona_1
        ),
        PersonaInfo(
            "Mindful Eater",
            "I'm health-conscious and being healthy and eating healthy is " +
                    "important to me. Although health means different things to " +
                    "different people, I make conscious lifestyle decisions about " +
                    "eating based on what I believe healthy means. I look for new " +
                    "recipes and healthy eating information on social media.",
            R.drawable.persona_2
        ),
        PersonaInfo(
            "Wellness Striver",
            "I aspire to be healthy (but struggle sometimes). Healthy eating " +
                    "is hard work! I've tried to improve my diet, but always find " +
                    "things that make it difficult to stick with the changes. Sometimes " +
                    "I notice recipe ideas or healthy eating hacks, and if it seems " +
                    "easy enough, I'll give it a go.",
            R.drawable.persona_3
        ),
        PersonaInfo(
            "Balance Seeker",
            "I try and live a balanced lifestyle, and I think that all foods " +
                    "are okay in moderation. I shouldn't have to feel guilty about " +
                    "eating a piece of cake now and again. I get all sorts of " +
                    "inspiration from social media like finding out about new " +
                    "restaurants, fun recipes and sometimes healthy eating tips.",
            R.drawable.persona_4
        ),
        PersonaInfo(
            "Health Procrastinator",
            "I'm contemplating healthy eating but it's not a priority for me " +
                    "right now. I know the basics about what it means to be healthy, " +
                    "but it doesn't seem relevant to me right now. I have taken a " +
                    "few steps to be healthier but I am not motivated to make it a " +
                    "high priority because I have too many other things going " +
                    "on in my life.",
            R.drawable.persona_5
        ),
        PersonaInfo(
            "Food Carefree",
            "I'm not bothered about healthy eating. I don't really see the point " +
                    "and I don't think about it. I don't really notice healthy eating" +
                    " tips or recipes and I don't care what I eat.",
            R.drawable.persona_6
        )
    )

    var showDialogForPersona by remember { mutableStateOf<PersonaInfo?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        personasList.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { persona ->
                    Button(
                        onClick = { showDialogForPersona = persona },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            persona.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    showDialogForPersona?.let { persona ->
        AlertDialog(
            onDismissRequest = { showDialogForPersona = null },
            title = { Text(persona.name) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = persona.imageResId),
                        contentDescription = "${persona.name} Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = persona.description,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDialogForPersona = null },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text("Dismiss")
                }
            }
        )
    }
}