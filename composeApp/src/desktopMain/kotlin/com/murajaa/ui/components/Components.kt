package com.murajaa.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.pointerInput
import androidx.compose.ui.input.pointer.detectTapGestures

@Composable
fun ArabicText(
    text: String,
    fontSize: androidx.compose.ui.unit.Sp = 28.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    textAlign: androidx.compose.ui.text.TextAlign = androidx.compose.ui.text.TextAlign.Center,
    lineHeight: androidx.compose.ui.unit.Sp? = null
) {
    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        modifier = modifier,
        textAlign = textAlign,
        lineHeight = lineHeight,
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    )
}

@Composable
fun ArabicTextWithTranslation(
    arabic: String,
    translation: String,
    phonetic: String? = null,
    arabicSize: androidx.compose.ui.unit.Sp = 28.sp,
    translationSize: androidx.compose.ui.unit.Sp = 16.sp,
    phoneticSize: androidx.compose.ui.unit.Sp = 14.sp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        ArabicText(arabic, fontSize = arabicSize, fontWeight = FontWeight.Medium)
        phonetic?.let {
            Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(it, fontSize = phoneticSize, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, fontStyle = androidx.compose.ui.text.style.FontStyle.Italic)
        }
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(translation, fontSize = translationSize, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun FlashCard(
    front: @Composable () -> Unit,
    back: @Composable () -> Unit,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .padding(16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onFlip() })
                }
        ) {
            if (!isFlipped) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    front()
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    back()
                }
            }
        }
    }
}

@Composable
fun SRSAnswerButtons(
    onAgain: () -> Unit,
    onHard: () -> Unit,
    onGood: () -> Unit,
    onEasy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SRSButton("Encore", androidx.compose.material3.MaterialTheme.colorScheme.error, onAgain)
        SRSButton("Difficile", androidx.compose.material3.MaterialTheme.colorScheme.tertiary, onHard)
        SRSButton("Bon", androidx.compose.material3.MaterialTheme.colorScheme.primary, onGood)
        SRSButton("Facile", androidx.compose.material3.MaterialTheme.colorScheme.secondary, onEasy)
    }
}

@Composable
fun SRSButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun SRSProgressIndicator(
    dueCount: Int,
    newCount: Int,
    learningCount: Int,
    reviewCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProgressChip("À revoir", dueCount, androidx.compose.material3.MaterialTheme.colorScheme.error)
        ProgressChip("Nouveau", newCount, androidx.compose.material3.MaterialTheme.colorScheme.primary)
        ProgressChip("Apprentissage", learningCount, androidx.compose.material3.MaterialTheme.colorScheme.tertiary)
        ProgressChip("Révision", reviewCount, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun ProgressChip(label: String, count: Int, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().height(72.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun LessonCard(
    lesson: LessonItem,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) 
                androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer 
            else 
                androidx.compose.material3.MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${lesson.number}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) 
                        androidx.compose.material3.MaterialTheme.colorScheme.primary 
                    else 
                        androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(lesson.title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                lesson.titleAr?.let {
                    ArabicText(it, fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
                lesson.focus?.let {
                    Text(it, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            
            if (isCurrent) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Leçon actuelle", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            }
        }
    }
}

data class LessonItem(
    val id: Int,
    val number: Int,
    val title: String,
    val titleAr: String?,
    val focus: String?,
    val isCompleted: Boolean
)