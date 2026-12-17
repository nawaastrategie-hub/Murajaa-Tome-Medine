package com.murajaa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murajaa.data.repository.VocabRepository
import com.murajaa.domain.srs.SM2Algorithm
import com.murajaa.domain.tts.TTSProvider
import kotlinx.coroutines.CoroutineScope

@Composable
fun ReviewScreen(
    vocabRepository: VocabRepository,
    sm2: SM2Algorithm,
    ttsProvider: TTSProvider,
    scope: CoroutineScope,
    currentLesson: com.murajaa.ui.components.LessonItem,
    modifier: Modifier = Modifier
) {
    val testCards = remember {
        listOf("Carte 1", "Carte 2", "Carte 3")
    }
    
    var currentIndex by remember { mutableStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LinearProgressIndicator(
            progress = (currentIndex + 1).toFloat() / testCards.size,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Text("Cartes: ${testCards.size}", modifier = Modifier.padding(16.dp))

        val currentCard = testCards.getOrNull(currentIndex)
        
        if (currentCard != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Carte ${currentIndex + 1} / ${testCards.size}", fontSize = 18.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                    Text("Contenu: $currentCard", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                    
                    Button(
                        onClick = { showAnswer = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                    ) {
                        Text("Voir la réponse", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    }
                }
            }
        }
    }
}