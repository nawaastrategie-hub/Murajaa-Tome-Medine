package com.murajaa.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murajaa.data.db.DatabaseInitializer
import com.murajaa.data.repository.VocabRepository
import com.murajaa.domain.srs.SM2Algorithm
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.domain.stt.STTProvider
import com.murajaa.ui.components.LessonItem
import com.murajaa.ui.screens.ReviewScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun MurajaaApp(
    ttsProvider: TTSProvider,
    sttProvider: STTProvider,
    vocabRepository: VocabRepository,
    scope: CoroutineScope,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val sm2 = remember { SM2Algorithm() }
    val vocabRepo = vocabRepository

    val lessons = remember {
        listOf(
            LessonItem(1, 18, "Le Duel", "المثنى", "Formation du duel, accord adjectif/verbe, pronoms", false)
        )
    }
    val currentLesson = lessons.first()

    val isInitialized by remember { mutableIntStateOf(0) }
    if (isInitialized == 0) {
        scope.launch {
            DatabaseInitializer.initialize(vocabRepo, scope, isFirstRun = true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (selectedTab) {
                0 -> ReviewScreen(
                    vocabRepository = vocabRepo,
                    sm2 = sm2,
                    ttsProvider = ttsProvider,
                    scope = scope,
                    currentLesson = currentLesson
                )
                1 -> LessonPlaceholder(currentLesson = currentLesson, onStartReview = { selectedTab = 0 })
                2 -> ExercisesTab()
                3 -> SettingsTab()
            }
        }

        NavigationBar(modifier = Modifier.fillMaxWidth()) {
            val destinations = listOf(
                NavItem("Révision", Icons.Default.School),
                NavItem("Leçons", Icons.AutoMirrored.Filled.MenuBook),
                NavItem("Exercices", Icons.Default.FitnessCenter),
                NavItem("Réglages", Icons.Default.Settings),
            )
            destinations.forEachIndexed { index, item ->
                NavigationBarItem(
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label, fontSize = 12.sp) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                )
            }
        }
    }
}

data class NavItem(val label: String, val icon: ImageVector)

@Composable
fun LessonPlaceholder(
    currentLesson: LessonItem,
    onStartReview: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(currentLesson.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(currentLesson.titleAr ?: "", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Text(currentLesson.focus ?: "", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.padding(top = 24.dp))
            androidx.compose.material3.Button(
                onClick = onStartReview,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp).height(56.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ) {
                Text("Commencer la révision", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = androidx.compose.ui.graphics.Color.White)
            }
        }
    }
}

@Composable
fun ExercisesTab() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Quiz,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Text("Exercices", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(
                "QCM, Trous, Transformation, Traduction",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsTab() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Text("Réglages", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        }
    }
}